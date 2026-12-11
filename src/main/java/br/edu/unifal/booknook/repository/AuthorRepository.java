package br.edu.unifal.booknook.repository;

import br.edu.unifal.booknook.domain.Author;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthorRepository extends JpaRepository<Author, Long> {

    Optional<Author> findFirstByNameIgnoreCase(String name);
}
