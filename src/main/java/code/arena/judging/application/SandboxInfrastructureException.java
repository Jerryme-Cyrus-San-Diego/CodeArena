package code.arena.judging.application;

public class SandboxInfrastructureException extends RuntimeException {
    public SandboxInfrastructureException(String message) {
        super(message);
    }

    public SandboxInfrastructureException(String message, Throwable cause) {
        super(message, cause);
    }
}
