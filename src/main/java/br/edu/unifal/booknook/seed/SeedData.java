package br.edu.unifal.booknook.seed;

import java.util.List;

/** The shape of src/main/resources/seed.json, read with Jackson. */
public record SeedData(
        List<SeedCountry> countries,
        List<SeedAuthor> authors,
        List<SeedTheme> themes,
        List<SeedBook> books,
        List<SeedReading> readings) {

    public record SeedCountry(Long id, String name) {
    }

    public record SeedAuthor(Long id, String name, Long countryId, String birthDate, String deathDate) {
    }

    public record SeedTheme(Long id, String name) {
    }

    public record SeedBook(Long id, String title, List<Long> authorIds, Integer publicationYear,
                           String form, String mode, String content, List<Long> themeIds) {
    }

    public record SeedReading(Long id, Long bookId, String status, Integer yearRead, Double grade,
                              String recommendedBy, String priority, String notes) {
    }
}
