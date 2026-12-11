package br.edu.unifal.booknook.dto;

import br.edu.unifal.booknook.domain.Author;
import br.edu.unifal.booknook.domain.Book;
import br.edu.unifal.booknook.domain.Country;
import br.edu.unifal.booknook.domain.Reading;
import br.edu.unifal.booknook.domain.Theme;

import java.time.LocalDate;

/** Entity -> DTO conversions. The API never exposes JPA entities directly. */
public final class Mapper {

    private Mapper() {
    }

    public static CountryDto toDto(Country c) {
        return new CountryDto(c.getId(), c.getName());
    }

    public static ThemeDto toDto(Theme t) {
        return new ThemeDto(t.getId(), t.getName());
    }

    public static AuthorDto toDto(Author a) {
        return new AuthorDto(a.getId(), a.getName(),
                a.getCountry() == null ? null : a.getCountry().getId(),
                text(a.getBirthDate()), text(a.getDeathDate()));
    }

    public static BookDto toDto(Book b) {
        return new BookDto(b.getId(), b.getTitle(),
                b.getAuthors().stream().map(Author::getId).toList(),
                b.getPublicationYear(), b.getForm(), b.getMode(), b.getContent(),
                b.getThemes().stream().map(Theme::getId).sorted().toList());
    }

    public static ReadingDto toDto(Reading r) {
        return new ReadingDto(r.getId(), r.getBook().getId(), r.getStatus(), r.getYearRead(), r.getMonthRead(),
                r.getGrade(), r.getRecommendedBy(), r.getPriority(), r.getNotes());
    }

    private static String text(LocalDate date) {
        return date == null ? null : date.toString();
    }
}
