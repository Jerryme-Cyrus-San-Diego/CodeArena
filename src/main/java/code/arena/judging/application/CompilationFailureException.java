package code.arena.judging.application;

public class CompilationFailureException extends RuntimeException {
    public CompilationFailureException() {
        super("Submitted Java source could not be compiled");
    }
}
