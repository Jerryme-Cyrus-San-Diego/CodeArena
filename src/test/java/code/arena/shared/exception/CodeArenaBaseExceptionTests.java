package code.arena.shared.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CodeArenaBaseExceptionTests {

    @Test
    void defaultsToInternalServerError() {
        CodeArenaBaseException exception = new CodeArenaBaseException("Unexpected failure");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exception.getStatus());
        assertEquals("INTERNAL_SERVER_ERROR", exception.getErrorCode());
    }

    @Test
    void preservesExplicitStatusAndErrorCode() {
        CodeArenaBaseException exception = new CodeArenaBaseException("Conflict", HttpStatus.CONFLICT);

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
        assertEquals("CONFLICT", exception.getErrorCode());
    }
}
