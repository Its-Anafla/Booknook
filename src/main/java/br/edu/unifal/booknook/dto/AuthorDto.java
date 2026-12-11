package br.edu.unifal.booknook.dto;

/** Same shape as seed.json: dates are "YYYY-MM-DD" strings or null. */
public record AuthorDto(Long id, String name, Long countryId, String birthDate, String deathDate) {
}
