package br.edu.unifal.booknook.dto;

import jakarta.validation.constraints.NotBlank;

/** Dates come as text so an invalid date becomes a field error instead of a parse failure. */
public record AuthorRequest(
        @NotBlank(message = "Name is required.") String name,
        Long countryId,
        String birthDate,
        String deathDate) {
}
