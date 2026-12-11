package br.edu.unifal.booknook.exception;

import org.springframework.http.HttpStatus;

import java.util.List;

/** 404, e.g. "Book 999 not found". */
public class NotFoundException extends ApiException {

    public NotFoundException(String what, Long id) {
        super(HttpStatus.NOT_FOUND, what + " " + id + " not found", List.of());
    }
}
