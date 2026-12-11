package br.edu.unifal.booknook.repository;

import br.edu.unifal.booknook.domain.Country;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CountryRepository extends JpaRepository<Country, Long> {
}
