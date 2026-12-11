package br.edu.unifal.booknook.service;

import br.edu.unifal.booknook.exception.FieldMessage;
import br.edu.unifal.booknook.exception.ValidationException;

import java.util.ArrayList;
import java.util.List;

/** Collects field errors while a service checks the rules, then throws them all at once as a 400. */
final class Errors {

    private final List<FieldMessage> list = new ArrayList<>();

    void add(String field, String message) {
        list.add(new FieldMessage(field, message));
    }

    void throwIfAny() {
        if (!list.isEmpty()) {
            throw new ValidationException(list);
        }
    }

    static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /** Trims text and turns "" into null. */
    static String clean(String value) {
        return isBlank(value) ? null : value.trim();
    }
}
