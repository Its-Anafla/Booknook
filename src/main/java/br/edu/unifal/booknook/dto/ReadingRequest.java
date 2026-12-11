package br.edu.unifal.booknook.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * bookId is optional here: on POST /api/books/{id}/readings the book comes from the URL;
 * on PUT /api/readings/{id} it may move the reading to another book.
 */
public record ReadingRequest(
        Long bookId,
        @NotBlank(message = "Choose a status for this reading.") String status,
        Integer yearRead,
        Integer monthRead,
        Double grade,
        String recommendedBy,
        String priority,
        String notes) {
}
