package code.arena.shared.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class CodeArenaBaseException extends RuntimeException {

    private HttpStatus status;
    private String errorCode;

    public CodeArenaBaseException(String message) {
        super(message);
        this.status = HttpStatus.INTERNAL_SERVER_ERROR;
        this.errorCode = this.status.name();
    }

    public CodeArenaBaseException(String message, HttpStatus status) {

    }

}
