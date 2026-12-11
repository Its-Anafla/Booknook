package br.edu.unifal.booknook.service;

import br.edu.unifal.booknook.domain.Author;
import br.edu.unifal.booknook.domain.Book;
import br.edu.unifal.booknook.domain.Country;
import br.edu.unifal.booknook.dto.AuthorDto;
import br.edu.unifal.booknook.dto.AuthorRequest;
import br.edu.unifal.booknook.dto.Mapper;
import br.edu.unifal.booknook.exception.ConflictException;
import br.edu.unifal.booknook.exception.NotFoundException;
import br.edu.unifal.booknook.repository.AuthorRepository;
import br.edu.unifal.booknook.repository.BookRepository;
import br.edu.unifal.booknook.repository.CountryRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AuthorService {

    private final AuthorRepository authors;
    private final CountryRepository countries;
    private final BookRepository books;

    public AuthorService(AuthorRepository authors, CountryRepository countries, BookRepository books) {
        this.authors = authors;
        this.countries = countries;
        this.books = books;
    }

    @Transactional(readOnly = true)
    public List<AuthorDto> findAll() {
        return authors.findAll(Sort.by("id")).stream().map(Mapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public AuthorDto findById(Long id) {
        return Mapper.toDto(get(id));
    }

    public AuthorDto create(AuthorRequest request) {
        Valid v = validate(request, null);
        Author author = new Author(v.name, v.country, v.birthDate, v.deathDate);
        return Mapper.toDto(authors.save(author));
    }

    public AuthorDto update(Long id, AuthorRequest request) {
        Author author = get(id);
        Valid v = validate(request, id);
        author.update(v.name, v.country, v.birthDate, v.deathDate);
        return Mapper.toDto(author);
    }

    /** FR-01: an author linked to books cannot be deleted; the 409 message names the books. */
    public void delete(Long id) {
        Author author = get(id);
        List<Book> linked = books.findByAuthorId(id);
        if (!linked.isEmpty()) {
            String titles = linked.stream().map(Book::getTitle).collect(Collectors.joining(", "));
            String count = linked.size() == 1 ? "1 book" : linked.size() + " books";
            throw new ConflictException("Author is linked to " + count + ": " + titles);
        }
        authors.delete(author);
    }

    private Author get(Long id) {
        return authors.findById(id).orElseThrow(() -> new NotFoundException("Author", id));
    }

    private record Valid(String name, Country country, LocalDate birthDate, LocalDate deathDate) {
    }

    /** Section 4 rules for Author. Field errors -> 400, duplicate name -> 409. */
    private Valid validate(AuthorRequest request, Long currentId) {
        Errors errors = new Errors();

        String name = Errors.clean(request.name());
        if (name == null) {
            errors.add("name", "Name is required.");
        }

        Country country = null;
        if (request.countryId() != null) {
            country = countries.findById(request.countryId()).orElse(null);
            if (country == null) {
                errors.add("countryId", "Choose a country from the list.");
            }
        }

        LocalDate birth = parseDate(request.birthDate(), "birthDate", errors);
        LocalDate death = parseDate(request.deathDate(), "deathDate", errors);
        if (birth != null && birth.isAfter(LocalDate.now())) {
            errors.add("birthDate", "Birth date cannot be in the future.");
        }
        if (birth != null && death != null && !death.isAfter(birth)) {
            errors.add("deathDate", "Death date must be after the birth date.");
        }
        errors.throwIfAny();

        authors.findFirstByNameIgnoreCase(name)
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new ConflictException("An author named \"" + name + "\" already exists.");
                });

        return new Valid(name, country, birth, death);
    }

    /** "YYYY-MM-DD" (strict: 2023-02-30 is rejected) or blank. */
    private static LocalDate parseDate(String text, String field, Errors errors) {
        if (Errors.isBlank(text)) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            errors.add(field, "Enter a valid date.");
            return null;
        }
    }
}
