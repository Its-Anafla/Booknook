package br.edu.unifal.booknook.repository;

import br.edu.unifal.booknook.domain.Reading;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReadingRepository extends JpaRepository<Reading, Long> {

    List<Reading> findByBookIdOrderByIdAsc(Long bookId);

    long countByBookId(Long bookId);
}
