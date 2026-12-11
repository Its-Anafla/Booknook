package br.edu.unifal.booknook.exception;

import java.util.List;

/** The single error body used for 400, 404 and 409 (Section 7 of the statement). */
public record ApiErrorResponse(int status, String message, List<FieldMessage> errors) {
}
