package code.arena.shared.exception;

import org.springframework.http.HttpStatus;

public class CodeArenaBaseException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;

    public CodeArenaBaseException(String message) {
        this(message, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public CodeArenaBaseException(String message, HttpStatus status) {
        super(message);
        this.status = status;
        this.errorCode = status.name();
    }

    public CodeArenaBaseException(String message, HttpStatus status, Throwable cause) {
        super(message, cause);
        this.status = status;
        this.errorCode = status.name();
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getErrorCode() {
        return errorCode;
    }

}
