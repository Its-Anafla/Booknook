package br.edu.unifal.booknook.exception;

import org.springframework.http.HttpStatus;

import java.util.List;

/** 400 with one entry per invalid field. */
public class ValidationException extends ApiException {

    public ValidationException(List<FieldMessage> errors) {
        super(HttpStatus.BAD_REQUEST, "Validation failed", errors);
    }
}
