package br.edu.unifal.booknook.service;

import br.edu.unifal.booknook.dto.CountryDto;
import br.edu.unifal.booknook.dto.Mapper;
import br.edu.unifal.booknook.repository.CountryRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Read-only: the country list comes from the seed and cannot be changed through the API. */
@Service
@Transactional(readOnly = true)
public class CountryService {

    private final CountryRepository countries;

    public CountryService(CountryRepository countries) {
        this.countries = countries;
    }

    public List<CountryDto> findAll() {
        return countries.findAll(Sort.by("id")).stream().map(Mapper::toDto).toList();
    }
}
