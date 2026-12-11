package br.edu.unifal.booknook.repository;

import br.edu.unifal.booknook.domain.Theme;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ThemeRepository extends JpaRepository<Theme, Long> {

    Optional<Theme> findFirstByNameIgnoreCase(String name);
}
