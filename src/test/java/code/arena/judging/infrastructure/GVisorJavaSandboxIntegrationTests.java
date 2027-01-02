package code.arena.judging.infrastructure;

import code.arena.judging.application.CompiledJavaProgram;
import code.arena.judging.application.CompilationFailureException;
import code.arena.judging.application.OutputComparator;
import code.arena.judging.application.SandboxExecutionResult;
import code.arena.judging.domain.TestCaseVerdict;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfSystemProperty(named = "codearena.judging.gvisor.integration", matches = "true")
class GVisorJavaSandboxIntegrationTests {
    private static final String SOURCE = """
            import java.util.Scanner;

            public class Main {
                public static void main(String[] args) {
                    Scanner scanner = new Scanner(System.in);
                    System.out.println(scanner.nextInt() + scanner.nextInt());
                }
            }
            """;

    @TempDir
    Path temporaryRoot;

    @Test
    void compilesAndExecutesInsideRunscAndCleansWorkspace() {
        requireLinuxRunsc();
        GVisorJavaSandbox sandbox = sandbox();
        UUID submissionId = UUID.randomUUID();
        UUID attemptId = UUID.randomUUID();
        CompiledJavaProgram program = sandbox.compile(
                submissionId, attemptId, SOURCE, 268_435_456L);

        try {
            SandboxExecutionResult accepted = sandbox.execute(
                    program, UUID.randomUUID(), "2 7\n", "9", 2_000, 268_435_456L);
            SandboxExecutionResult wrongAnswer = sandbox.execute(
                    program, UUID.randomUUID(), "2 7\n", "10", 2_000, 268_435_456L);

            assertEquals(TestCaseVerdict.ACCEPTED, accepted.verdict());
            assertEquals(TestCaseVerdict.WRONG_ANSWER, wrongAnswer.verdict());
            assertTrue(accepted.executionTimeMillis() >= 0);
        } finally {
            sandbox.cleanup(program);
        }
        assertFalse(Files.exists(program.workDirectory()));
    }

    @Test
    void classifiesCompileFailuresWithoutExecutingThem() {
        requireLinuxRunsc();
        GVisorJavaSandbox sandbox = sandbox();

        assertThrows(CompilationFailureException.class,
                () -> sandbox.compile(
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        "public class Main { this is not Java }",
                        268_435_456L));
    }

    private GVisorJavaSandbox sandbox() {
        return new GVisorJavaSandbox(
                temporaryRoot.toString(),
                System.getProperty("codearena.judging.java-image", "eclipse-temurin:21-jdk-jammy"),
                536_870_912L,
                10_000L,
                new OutputComparator());
    }

    private static void requireLinuxRunsc() {
        assertTrue(System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("linux"),
                "gVisor integration tests must run on Linux");
        try {
            Process process = new ProcessBuilder("docker", "info", "--format", "{{json .Runtimes}}")
                    .redirectErrorStream(true)
                    .start();
            byte[] output = process.getInputStream().readAllBytes();
            boolean completed = process.waitFor(15, java.util.concurrent.TimeUnit.SECONDS);
            assertTrue(completed, "Timed out while checking Docker runtimes");
            assertEquals(0, process.exitValue(), new String(output, StandardCharsets.UTF_8));
            assertTrue(new String(output, StandardCharsets.UTF_8).contains("\"runsc\""),
                    "Docker must have the runsc runtime configured");
        } catch (IOException exception) {
            throw new AssertionError("Could not inspect Docker runtimes", exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new AssertionError("Interrupted while checking Docker runtimes", exception);
        }
    }
}
