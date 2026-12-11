package br.edu.unifal.booknook.service;

import br.edu.unifal.booknook.domain.Author;
import br.edu.unifal.booknook.domain.Book;
import br.edu.unifal.booknook.domain.Reading;
import br.edu.unifal.booknook.domain.Theme;
import br.edu.unifal.booknook.dto.BookDto;
import br.edu.unifal.booknook.dto.BookRequest;
import br.edu.unifal.booknook.dto.Mapper;
import br.edu.unifal.booknook.exception.NotFoundException;
import br.edu.unifal.booknook.repository.AuthorRepository;
import br.edu.unifal.booknook.repository.BookRepository;
import br.edu.unifal.booknook.repository.ReadingRepository;
import br.edu.unifal.booknook.repository.ThemeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@Transactional
public class BookService {

    private final BookRepository books;
    private final AuthorRepository authors;
    private final ThemeRepository themes;
    private final ReadingRepository readings;

    public BookService(BookRepository books, AuthorRepository authors, ThemeRepository themes,
                       ReadingRepository readings) {
        this.books = books;
        this.authors = authors;
        this.themes = themes;
        this.readings = readings;
    }

    @Transactional(readOnly = true)
    public List<BookDto> findAll() {
        return books.findAll(Sort.by("id")).stream().map(Mapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public BookDto findById(Long id) {
        return Mapper.toDto(get(id));
    }

    public BookDto create(BookRequest request) {
        Book book = new Book(request.title() == null ? null : request.title().trim());
        apply(book, request, true);
        return Mapper.toDto(books.save(book));
    }

    public BookDto update(Long id, BookRequest request) {
        Book book = get(id);
        apply(book, request, false);
        return Mapper.toDto(book);
    }

    /** Deleting a book also deletes its readings. */
    public void delete(Long id) {
        Book book = get(id);
        readings.deleteAll(readings.findByBookIdOrderByIdAsc(id));
        books.delete(book);
    }

    Book get(Long id) {
        return books.findById(id).orElseThrow(() -> new NotFoundException("Book", id));
    }

    /** Section 4 rules for Book; on success copies the values into the entity. */
    private void apply(Book book, BookRequest request, boolean isNew) {
        Errors errors = new Errors();

        String title = Errors.clean(request.title());
        if (title == null) {
            errors.add("title", "Title is required.");
        } else {
            // Same rule as the frontend: titles are unique, checked only when the title is new or edited.
            boolean changed = isNew || !title.equalsIgnoreCase(book.getTitle());
            boolean taken = books.findByTitleIgnoreCase(title).stream()
                    .anyMatch(other -> !Objects.equals(other.getId(), book.getId()));
            if (changed && taken) {
                errors.add("title", "A book titled \"" + title
                        + "\" already exists. To read it again, add a new reading to that book.");
            }
        }

        Integer year = request.publicationYear();
        if (year != null) {
            if (year == 0) {
                errors.add("publicationYear", "There is no year 0. Use 1 for 1 AD or -1 for 1 BC.");
            } else if (year > Year.now().getValue()) {
                errors.add("publicationYear", "Publication year cannot be in the future.");
            } else if (!isNew) {
                // A reading can't be earlier than the publication year, so check the existing readings too.
                readings.findByBookIdOrderByIdAsc(book.getId()).stream()
                        .map(Reading::getYearRead)
                        .filter(Objects::nonNull)
                        .filter(read -> read < year)
                        .min(Integer::compare)
                        .ifPresent(read -> errors.add("publicationYear",
                                "This book has a reading in " + read + ", before that publication year."));
            }
        }

        String form = Errors.clean(request.form());
        String mode = Errors.clean(request.mode());
        String content = Errors.clean(request.content());
        if (form != null && !Vocabulary.FORMS.contains(form)) errors.add("form", "Choose a value from the list.");
        if (mode != null && !Vocabulary.MODES.contains(mode)) errors.add("mode", "Choose a value from the list.");
        if (content != null && !Vocabulary.CONTENTS.contains(content)) errors.add("content", "Choose a value from the list.");

        // Authors: selected from existing records, never retyped. Repeated IDs are ignored.
        List<Author> bookAuthors = new ArrayList<>();
        for (Long authorId : new LinkedHashSet<>(nonNull(request.authorIds()))) {
            authors.findById(authorId).ifPresentOrElse(bookAuthors::add,
                    () -> errors.add("authorIds", "Choose authors from the existing list."));
        }

        // Themes: existing records only (new ones are created first via POST /api/themes); no duplicates.
        List<Long> themeIds = nonNull(request.themeIds());
        Set<Long> seen = new HashSet<>();
        List<Theme> bookThemes = new ArrayList<>();
        boolean unknownTheme = false;
        for (Long themeId : themeIds) {
            if (!seen.add(themeId)) continue;
            Theme theme = themes.findById(themeId).orElse(null);
            if (theme == null) unknownTheme = true;
            else bookThemes.add(theme);
        }
        if (unknownTheme) errors.add("themeIds", "Choose themes from the existing list.");
        if (seen.size() != themeIds.size()) errors.add("themeIds", "Each theme can only be used once.");

        errors.throwIfAny();
        book.update(title, dedupe(bookAuthors), year, form, mode, content, bookThemes);
    }

    private static <T> List<T> nonNull(List<T> list) {
        return list == null ? List.of() : list.stream().filter(Objects::nonNull).toList();
    }

    private static List<Author> dedupe(List<Author> list) {
        return new ArrayList<>(new LinkedHashSet<>(list));
    }
}
