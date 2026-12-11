package br.edu.unifal.booknook.exception;

import org.springframework.http.HttpStatus;

import java.util.List;

/** 409: duplicate author/theme name, or deleting an author still linked to books. */
public class ConflictException extends ApiException {

    public ConflictException(String message) {
        super(HttpStatus.CONFLICT, message, List.of());
    }
}
