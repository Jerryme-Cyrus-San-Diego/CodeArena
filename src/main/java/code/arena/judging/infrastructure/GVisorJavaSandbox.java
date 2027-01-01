package code.arena.judging.infrastructure;

import code.arena.judging.application.CompiledJavaProgram;
import code.arena.judging.application.CompilationFailureException;
import code.arena.judging.application.JavaSandbox;
import code.arena.judging.application.OutputComparator;
import code.arena.judging.application.SandboxExecutionResult;
import code.arena.judging.application.SandboxInfrastructureException;
import code.arena.judging.domain.TestCaseVerdict;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@Component
@Profile("judging-worker")
public class GVisorJavaSandbox implements JavaSandbox {
    private static final int MAX_CAPTURED_OUTPUT_BYTES = 1_048_576;
    private static final long COMPILATION_TIMEOUT_MILLIS = 30_000;
    private static final long DOCKER_STARTUP_ALLOWANCE_MILLIS = 10_000;
    private static final long CLEANUP_TIMEOUT_SECONDS = 5;

    private final Path temporaryRoot;
    private final String image;
    private final long maximumMemoryBytes;
    private final long maximumExecutionTimeMillis;
    private final OutputComparator outputComparator;

    public GVisorJavaSandbox(
            @Value("${codearena.judging.temp-directory:/tmp/codearena-judging}") String temporaryRoot,
            @Value("${codearena.judging.java-image:eclipse-temurin:21-jdk-jammy}") String image,
            @Value("${codearena.judging.max-memory-bytes:536870912}") long maximumMemoryBytes,
            @Value("${codearena.judging.max-execution-time-millis:10000}") long maximumExecutionTimeMillis,
            OutputComparator outputComparator) {
        this.temporaryRoot = Path.of(temporaryRoot);
        this.image = image;
        this.maximumMemoryBytes = maximumMemoryBytes;
        this.maximumExecutionTimeMillis = maximumExecutionTimeMillis;
        this.outputComparator = outputComparator;
    }

    @Override
    public CompiledJavaProgram compile(
            UUID submissionId, UUID attemptId, String sourceCode, long memoryLimitBytes) {
        requireLinuxWorker();
        Path root = null;
        try {
            Files.createDirectories(temporaryRoot);
            root = Files.createTempDirectory(temporaryRoot, "submission-" + submissionId + "-");
            setPermissions(root, "rwx--x--x");
            Path sourceDirectory = Files.createDirectory(root.resolve("source"));
            Path classesDirectory = Files.createDirectory(root.resolve("classes"));
            setPermissions(sourceDirectory, "rwxr-xr-x");
            setPermissions(classesDirectory, "rwxrwxrwx");
            Path source = Files.writeString(
                    sourceDirectory.resolve("Main.java"),
                    sourceCode,
                    StandardCharsets.UTF_8);
            setPermissions(source, "rw-r--r--");
        } catch (IOException | UnsupportedOperationException exception) {
            if (root != null) {
                try {
                    deleteTree(root);
                } catch (SandboxInfrastructureException cleanupException) {
                    exception.addSuppressed(cleanupException);
                }
            }
            throw new SandboxInfrastructureException("Could not prepare the isolated compile workspace", exception);
        }

        CompiledJavaProgram program = new CompiledJavaProgram(submissionId, attemptId, root);
        String containerName = containerName("compile", submissionId, attemptId);
        List<String> command = baseCommand(containerName, memoryLimitBytes);
        command.addAll(List.of(
                "--mount", mount(program.sourceDirectory(), "/workspace", true),
                "--mount", mount(program.classesDirectory(), "/build", false),
                image,
                "javac",
                "-d", "/build",
                "/workspace/Main.java"));
        try {
            ProcessResult result = run(command, null, Duration.ofMillis(COMPILATION_TIMEOUT_MILLIS), containerName);
            if (result.timedOut()) {
                throw new SandboxInfrastructureException("The isolated Java compiler exceeded its time budget");
            }
            if (isDockerInfrastructureExit(result.exitCode())) {
                throw new SandboxInfrastructureException("The gVisor runtime could not start the compiler container");
            }
            if (result.exitCode() != 0) {
                cleanup(program);
                throw new CompilationFailureException();
            }
            return program;
        } catch (SandboxInfrastructureException | CompilationFailureException exception) {
            cleanup(program);
            throw exception;
        }
    }

    @Override
    public SandboxExecutionResult execute(
            CompiledJavaProgram program,
            UUID testCaseId,
            String input,
            String expectedOutput,
            long timeLimitMillis,
            long memoryLimitBytes) {
        long boundedTimeMillis = Math.min(timeLimitMillis, maximumExecutionTimeMillis);
        long boundedMemoryBytes = Math.min(memoryLimitBytes, maximumMemoryBytes);
        Path inputDirectory = program.workDirectory().resolve("input-" + testCaseId);
        try {
            Files.createDirectory(inputDirectory);
            setPermissions(inputDirectory, "rwxr-xr-x");
            Path inputFile = Files.writeString(inputDirectory.resolve("input.txt"), input, StandardCharsets.UTF_8);
            setPermissions(inputFile, "rw-r--r--");
        } catch (IOException | UnsupportedOperationException exception) {
            throw new SandboxInfrastructureException("Could not prepare the isolated test input", exception);
        }

        String containerName = containerName("run", program.submissionId(), testCaseId);
        List<String> command = baseCommand(containerName, boundedMemoryBytes);
        command.addAll(List.of(
                "--mount", mount(program.sourceDirectory(), "/workspace", true),
                "--mount", mount(program.classesDirectory(), "/build", true),
                "--mount", mount(inputDirectory, "/input", true),
                image,
                "/bin/sh",
                "-c",
                timeoutCommand(boundedTimeMillis, boundedMemoryBytes)));
        long startedAt = System.nanoTime();
        ProcessResult result;
        try {
            long processTimeout = boundedTimeMillis + DOCKER_STARTUP_ALLOWANCE_MILLIS;
            result = run(command, null, Duration.ofMillis(processTimeout), containerName);
        } finally {
            deleteTree(inputDirectory);
        }
        long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt);

        if (result.timedOut() || result.exitCode() == 124) {
            return new SandboxExecutionResult(TestCaseVerdict.TIME_LIMIT_EXCEEDED, elapsedMillis, null);
        }
        if (result.exitCode() == 137) {
            return new SandboxExecutionResult(TestCaseVerdict.MEMORY_LIMIT_EXCEEDED, elapsedMillis, null);
        }
        if (isDockerInfrastructureExit(result.exitCode())) {
            throw new SandboxInfrastructureException("The gVisor runtime could not start a test container");
        }
        if (result.exitCode() != 0 || result.outputTruncated()) {
            return new SandboxExecutionResult(TestCaseVerdict.RUNTIME_ERROR, elapsedMillis, null);
        }

        String actualOutput = new String(result.stdout(), StandardCharsets.UTF_8);
        TestCaseVerdict verdict = outputComparator.matches(expectedOutput, actualOutput)
                ? TestCaseVerdict.ACCEPTED
                : TestCaseVerdict.WRONG_ANSWER;
        return new SandboxExecutionResult(verdict, elapsedMillis, null);
    }

    @Override
    public void cleanup(CompiledJavaProgram program) {
        deleteTree(program.workDirectory());
    }

    private List<String> baseCommand(String containerName, long memoryLimitBytes) {
        long boundedMemoryBytes = Math.min(memoryLimitBytes, maximumMemoryBytes);
        List<String> command = new ArrayList<>(List.of(
                "docker", "run", "--rm",
                "--runtime=runsc",
                "--name", containerName,
                "--network=none",
                "--read-only",
                "--tmpfs", "/tmp:rw,nosuid,nodev,noexec,size=64m",
                "--memory", boundedMemoryBytes + "b",
                "--memory-swap", boundedMemoryBytes + "b",
                "--cpus=1",
                "--pids-limit=64",
                "--cap-drop=ALL",
                "--security-opt=no-new-privileges",
                "--user=65534:65534"));
        return command;
    }

    private static String mount(Path source, String target, boolean readOnly) {
        String path = source.toAbsolutePath().normalize().toString();
        if (path.contains(",")) {
            throw new SandboxInfrastructureException("Sandbox mount paths cannot contain commas");
        }
        return "type=bind,source=" + path + ",target=" + target + (readOnly ? ",readonly" : "");
    }

    private static String timeoutCommand(long timeLimitMillis, long memoryLimitBytes) {
        double seconds = timeLimitMillis / 1000.0;
        long heapMegabytes = Math.max(16, memoryLimitBytes * 3 / 4 / (1024 * 1024));
        return "exec timeout --signal=KILL --kill-after=1s "
                + String.format(Locale.ROOT, "%.3fs", seconds)
                + " java -Xmx" + heapMegabytes + "m -Djava.io.tmpdir=/tmp -cp /build Main < /input/input.txt";
    }

    private static boolean isDockerInfrastructureExit(int exitCode) {
        return exitCode == 125 || exitCode == 126 || exitCode == 127;
    }

    private static String containerName(String operation, UUID submissionId, UUID targetId) {
        return "ca-" + operation + "-" + submissionId.toString().replace("-", "")
                + "-" + targetId.toString().replace("-", "");
    }

    private static void setPermissions(Path path, String permissions) throws IOException {
        Files.setPosixFilePermissions(path, PosixFilePermissions.fromString(permissions));
    }

    private static ProcessResult run(
            List<String> command, byte[] standardInput, Duration timeout, String containerName) {
        Process process;
        try {
            process = new ProcessBuilder(command).start();
        } catch (IOException exception) {
            throw new SandboxInfrastructureException("Could not start Docker for gVisor execution", exception);
        }

        try (ExecutorService streams = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<CapturedBytes> stdout = streams.submit(() -> capture(process.getInputStream()));
            Future<CapturedBytes> stderr = streams.submit(() -> capture(process.getErrorStream()));
            try (OutputStream input = process.getOutputStream()) {
                if (standardInput != null) {
                    input.write(standardInput);
                }
            } catch (IOException exception) {
                if (process.isAlive()) {
                    stopContainer(containerName);
                    throw new SandboxInfrastructureException("Could not provide input to the sandbox process", exception);
                }
            }

            boolean completed;
            try {
                completed = process.waitFor(timeout.toMillis(), TimeUnit.MILLISECONDS);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                stopContainer(containerName);
                throw new SandboxInfrastructureException("Interrupted while waiting for the sandbox", exception);
            }
            if (!completed) {
                stopContainer(containerName);
                process.destroyForcibly();
                return new ProcessResult(124, new byte[0], new byte[0], true, false);
            }
            CapturedBytes capturedOut = awaitCapture(stdout);
            CapturedBytes capturedErr = awaitCapture(stderr);
            byte[] combined = concatenate(capturedOut.bytes(), capturedErr.bytes());
            return new ProcessResult(
                    process.exitValue(),
                    capturedOut.bytes(),
                    combined,
                    false,
                    capturedOut.truncated() || capturedErr.truncated());
        }
    }

    private static CapturedBytes capture(InputStream stream) throws IOException {
        try (stream; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            boolean truncated = false;
            int read;
            while ((read = stream.read(buffer)) != -1) {
                int remaining = MAX_CAPTURED_OUTPUT_BYTES - output.size();
                if (remaining > 0) {
                    output.write(buffer, 0, Math.min(read, remaining));
                }
                if (read > remaining) {
                    truncated = true;
                }
            }
            return new CapturedBytes(output.toByteArray(), truncated);
        }
    }

    private static CapturedBytes awaitCapture(Future<CapturedBytes> capture) {
        try {
            return capture.get(5, TimeUnit.SECONDS);
        } catch (Exception exception) {
            if (exception instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new SandboxInfrastructureException("Could not collect sandbox output", exception);
        }
    }

    private static byte[] concatenate(byte[] first, byte[] second) {
        byte[] result = new byte[Math.min(MAX_CAPTURED_OUTPUT_BYTES, first.length + second.length)];
        int firstLength = Math.min(first.length, result.length);
        System.arraycopy(first, 0, result, 0, firstLength);
        int secondLength = Math.min(second.length, result.length - firstLength);
        System.arraycopy(second, 0, result, firstLength, secondLength);
        return result;
    }

    private static void stopContainer(String containerName) {
        try {
            Process cleanup = new ProcessBuilder("docker", "rm", "--force", containerName).start();
            if (!cleanup.waitFor(CLEANUP_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                cleanup.destroyForcibly();
                throw new SandboxInfrastructureException("Timed out while stopping a sandbox container");
            }
        } catch (IOException exception) {
            throw new SandboxInfrastructureException("Could not stop a sandbox container", exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new SandboxInfrastructureException("Interrupted while stopping a sandbox container", exception);
        }
    }

    private static void deleteTree(Path root) {
        if (!Files.exists(root)) {
            return;
        }
        try (var paths = Files.walk(root)) {
            for (Path path : paths.sorted(java.util.Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(path);
            }
        } catch (IOException exception) {
            throw new SandboxInfrastructureException("Could not clean the sandbox workspace", exception);
        }
    }

    private static void requireLinuxWorker() {
        if (!System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("linux")) {
            throw new SandboxInfrastructureException("The gVisor worker must run on Linux");
        }
    }

    private record CapturedBytes(byte[] bytes, boolean truncated) {
    }

    private record ProcessResult(
            int exitCode, byte[] stdout, byte[] output, boolean timedOut, boolean outputTruncated) {
    }
}
