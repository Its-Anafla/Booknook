package br.edu.unifal.booknook.web;

import br.edu.unifal.booknook.dto.BookDto;
import br.edu.unifal.booknook.dto.BookRequest;
import br.edu.unifal.booknook.dto.ReadingDto;
import br.edu.unifal.booknook.dto.ReadingRequest;
import br.edu.unifal.booknook.service.BookService;
import br.edu.unifal.booknook.service.ReadingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService books;
    private final ReadingService readings;

    public BookController(BookService books, ReadingService readings) {
        this.books = books;
        this.readings = readings;
    }

    @GetMapping
    public List<BookDto> list() {
        return books.findAll();
    }

    @GetMapping("/{id}")
    public BookDto get(@PathVariable Long id) {
        return books.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookDto create(@Valid @RequestBody BookRequest request) {
        return books.create(request);
    }

    @PutMapping("/{id}")
    public BookDto update(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        return books.update(id, request);
    }

    /** Also deletes the book's readings. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        books.delete(id);
    }

    @GetMapping("/{id}/readings")
    public List<ReadingDto> listReadings(@PathVariable Long id) {
        return readings.findByBook(id);
    }

    @PostMapping("/{id}/readings")
    @ResponseStatus(HttpStatus.CREATED)
    public ReadingDto addReading(@PathVariable Long id, @Valid @RequestBody ReadingRequest request) {
        return readings.create(id, request);
    }
}
