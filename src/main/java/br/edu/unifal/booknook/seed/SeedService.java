package br.edu.unifal.booknook.seed;

import br.edu.unifal.booknook.domain.Author;
import br.edu.unifal.booknook.domain.Book;
import br.edu.unifal.booknook.domain.Country;
import br.edu.unifal.booknook.domain.Reading;
import br.edu.unifal.booknook.domain.Theme;
import br.edu.unifal.booknook.repository.AuthorRepository;
import br.edu.unifal.booknook.repository.BookRepository;
import br.edu.unifal.booknook.repository.CountryRepository;
import br.edu.unifal.booknook.repository.ReadingRepository;
import br.edu.unifal.booknook.repository.ThemeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads seed.json into the database (FR-07). Used at startup when the database is empty
 * and by POST /api/reset. The database generates new IDs; seed IDs are only used to link records.
 */
@Service
public class SeedService {

    private static final Logger log = LoggerFactory.getLogger(SeedService.class);

    private final ObjectMapper objectMapper;
    private final CountryRepository countries;
    private final ThemeRepository themes;
    private final AuthorRepository authors;
    private final BookRepository books;
    private final ReadingRepository readings;

    public SeedService(ObjectMapper objectMapper, CountryRepository countries, ThemeRepository themes,
                       AuthorRepository authors, BookRepository books, ReadingRepository readings) {
        this.objectMapper = objectMapper;
        this.countries = countries;
        this.themes = themes;
        this.authors = authors;
        this.books = books;
        this.readings = readings;
    }

    @Transactional(readOnly = true)
    public boolean isDatabaseEmpty() {
        return countries.count() == 0 && authors.count() == 0 && books.count() == 0
                && themes.count() == 0 && readings.count() == 0;
    }

    /** POST /api/reset: delete everything, then load the seed again (in one transaction). */
    @Transactional
    public void resetAndLoad() {
        readings.deleteAll();
        books.deleteAll();     // one by one, so the book_author / book_theme rows go too
        authors.deleteAll();
        themes.deleteAll();
        countries.deleteAll();
        readings.flush();      // run the deletes before the new inserts
        loadSeed();
    }

    /** Insert order: countries, themes, authors, books, readings, mapping seed IDs to saved entities. */
    @Transactional
    public void loadSeed() {
        SeedData seed = readSeedFile();

        Map<Long, Country> countryById = new HashMap<>();
        for (SeedData.SeedCountry c : list(seed.countries())) {
            countryById.put(c.id(), countries.save(new Country(c.name())));
        }

        Map<Long, Theme> themeById = new HashMap<>();
        for (SeedData.SeedTheme t : list(seed.themes())) {
            themeById.put(t.id(), themes.save(new Theme(t.name())));
        }

        Map<Long, Author> authorById = new HashMap<>();
        for (SeedData.SeedAuthor a : list(seed.authors())) {
            Country country = a.countryId() == null ? null : countryById.get(a.countryId());
            authorById.put(a.id(), authors.save(new Author(a.name(), country, date(a.birthDate()), date(a.deathDate()))));
        }

        Map<Long, Book> bookById = new HashMap<>();
        for (SeedData.SeedBook b : list(seed.books())) {
            Book book = new Book(b.title());
            book.update(b.title(),
                    list(b.authorIds()).stream().map(authorById::get).toList(),
                    b.publicationYear(), b.form(), b.mode(), b.content(),
                    list(b.themeIds()).stream().map(themeById::get).toList());
            bookById.put(b.id(), books.save(book));
        }

        for (SeedData.SeedReading r : list(seed.readings())) {
            Book book = bookById.get(r.bookId());
            Reading reading = new Reading(book);
            reading.update(book, r.status(), r.yearRead(), null, r.grade(),
                    r.recommendedBy(), r.priority(), r.notes());
            readings.save(reading);
        }

        log.info("Seed loaded: {} countries, {} themes, {} authors, {} books, {} readings",
                countryById.size(), themeById.size(), authorById.size(), bookById.size(), list(seed.readings()).size());
    }

    private SeedData readSeedFile() {
        try (InputStream in = new ClassPathResource("seed.json").getInputStream()) {
            return objectMapper.readValue(in, SeedData.class);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read seed.json", e);
        }
    }

    private static <T> List<T> list(List<T> value) {
        return value == null ? List.of() : value;
    }

    private static LocalDate date(String text) {
        return text == null || text.isBlank() ? null : LocalDate.parse(text);
    }
}
