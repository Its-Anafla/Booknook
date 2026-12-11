package br.edu.unifal.booknook.exception;

import org.springframework.http.HttpStatus;

import java.util.List;

/** Base class for the errors the services raise; turned into JSON by GlobalExceptionHandler. */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final List<FieldMessage> errors;

    public ApiException(HttpStatus status, String message, List<FieldMessage> errors) {
        super(message);
        this.status = status;
        this.errors = List.copyOf(errors);
    }

    public HttpStatus getStatus() { return status; }
    public List<FieldMessage> getErrors() { return errors; }
}
