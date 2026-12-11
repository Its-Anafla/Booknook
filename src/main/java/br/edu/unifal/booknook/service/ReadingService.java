package br.edu.unifal.booknook.service;

import br.edu.unifal.booknook.domain.Book;
import br.edu.unifal.booknook.domain.Reading;
import br.edu.unifal.booknook.dto.Mapper;
import br.edu.unifal.booknook.dto.ReadingDto;
import br.edu.unifal.booknook.dto.ReadingRequest;
import br.edu.unifal.booknook.exception.NotFoundException;
import br.edu.unifal.booknook.repository.BookRepository;
import br.edu.unifal.booknook.repository.ReadingRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class ReadingService {

    private final ReadingRepository readings;
    private final BookRepository books;

    public ReadingService(ReadingRepository readings, BookRepository books) {
        this.readings = readings;
        this.books = books;
    }

    /** All readings, for the reading log (the frontend sorts them). */
    @Transactional(readOnly = true)
    public List<ReadingDto> findAll() {
        return readings.findAll(Sort.by("id")).stream().map(Mapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ReadingDto findById(Long id) {
        return Mapper.toDto(get(id));
    }

    @Transactional(readOnly = true)
    public List<ReadingDto> findByBook(Long bookId) {
        getBook(bookId);
        return readings.findByBookIdOrderByIdAsc(bookId).stream().map(Mapper::toDto).toList();
    }

    /** POST /api/books/{bookId}/readings: the book comes from the URL. */
    public ReadingDto create(Long bookId, ReadingRequest request) {
        Book book = getBook(bookId);
        Reading reading = new Reading(book);
        apply(reading, book, request);
        return Mapper.toDto(readings.save(reading));
    }

    /** PUT /api/readings/{id}: bookId in the body is optional (keeps the current book when absent). */
    public ReadingDto update(Long id, ReadingRequest request) {
        Reading reading = get(id);
        Book book = request.bookId() == null ? reading.getBook() : getBook(request.bookId());
        apply(reading, book, request);
        return Mapper.toDto(reading);
    }

    public void delete(Long id) {
        readings.delete(get(id));
    }

    private Reading get(Long id) {
        return readings.findById(id).orElseThrow(() -> new NotFoundException("Reading", id));
    }

    private Book getBook(Long id) {
        return books.findById(id).orElseThrow(() -> new NotFoundException("Book", id));
    }

    /**
     * Section 4 rules for Reading. The server does not silently fix inconsistent data
     * (e.g. a priority on a Read reading): it rejects it, and the frontend clears those
     * fields when the status changes (FR-04).
     */
    private void apply(Reading reading, Book book, ReadingRequest request) {
        Errors errors = new Errors();
        String status = Errors.clean(request.status());
        if (status == null) {
            errors.add("status", "Choose a status for this reading.");
            errors.throwIfAny();
        }
        if (!Vocabulary.STATUSES.contains(status)) {
            errors.add("status", "Choose a status from the list.");
            errors.throwIfAny();
        }

        int currentYear = LocalDate.now().getYear();

        // Year read: required for Read, optional for Abandoned, empty otherwise.
        Integer year = request.yearRead();
        if (year == null) {
            if (Vocabulary.READ.equals(status)) errors.add("yearRead", "Year read is required when status is Read");
        } else if (!Vocabulary.allowsYearAndGrade(status)) {
            errors.add("yearRead", "Year read only applies to Read or Abandoned.");
        } else if (year == 0) {
            errors.add("yearRead", "Enter a whole year, like 2024.");
        } else if (year > currentYear) {
            errors.add("yearRead", "Year read cannot be in the future.");
        } else if (book.getPublicationYear() != null && year < book.getPublicationYear()) {
            int pub = book.getPublicationYear();
            errors.add("yearRead", "Year read cannot be before the publication year ("
                    + (pub < 0 ? (-pub) + " BC" : String.valueOf(pub)) + ").");
        }

        // Month read: optional extension used by the frontend's monthly chart. Only with Read and a year.
        Integer month = request.monthRead();
        if (month != null) {
            if (!Vocabulary.READ.equals(status)) {
                errors.add("monthRead", "Month read only applies to Read.");
            } else if (month < 1 || month > 12) {
                errors.add("monthRead", "Choose a month from the list.");
            } else if (year == null) {
                errors.add("monthRead", "Enter the year read first.");
            } else if (year == currentYear && month > LocalDate.now().getMonthValue()) {
                errors.add("monthRead", "Month read cannot be in the future.");
            }
        }

        // Grade: 0.0 to 10.0 in steps of 0.5; only for Read or Abandoned.
        Double grade = request.grade();
        if (grade != null) {
            if (!Vocabulary.allowsYearAndGrade(status)) {
                errors.add("grade", "Grade only applies to Read or Abandoned.");
            } else if (grade.isNaN() || grade < 0 || grade > 10 || Math.rint(grade * 2) != grade * 2) {
                errors.add("grade", "Grade must be between 0.0 and 10.0 in steps of 0.5");
            }
        }

        // Priority: only for Want to read.
        String priority = Errors.clean(request.priority());
        if (priority != null) {
            if (!Vocabulary.WANT_TO_READ.equals(status)) {
                errors.add("priority", "Priority only applies to Want to read.");
            } else if (!Vocabulary.PRIORITIES.contains(priority)) {
                errors.add("priority", "Choose High, Medium or Low.");
            }
        }

        errors.throwIfAny();
        reading.update(book, status, year, month, grade,
                Errors.clean(request.recommendedBy()), priority, Errors.clean(request.notes()));
    }
}
