package code.arena.judging.application;

import java.nio.file.Path;
import java.util.UUID;

public record CompiledJavaProgram(UUID submissionId, UUID attemptId, Path workDirectory) {
    public Path sourceDirectory() {
        return workDirectory.resolve("source");
    }

    public Path classesDirectory() {
        return workDirectory.resolve("classes");
    }
}
