package br.edu.unifal.booknook.repository;

import br.edu.unifal.booknook.domain.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    /** Books that list the given author (used to block deleting a linked author). */
    @Query("select b from Book b join b.authors a where a.id = :authorId order by b.title")
    List<Book> findByAuthorId(@Param("authorId") Long authorId);

    List<Book> findByTitleIgnoreCase(String title);
}
