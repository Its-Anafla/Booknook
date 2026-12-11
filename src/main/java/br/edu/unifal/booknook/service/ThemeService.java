package br.edu.unifal.booknook.service;

import br.edu.unifal.booknook.domain.Theme;
import br.edu.unifal.booknook.dto.Mapper;
import br.edu.unifal.booknook.dto.ThemeDto;
import br.edu.unifal.booknook.dto.ThemeRequest;
import br.edu.unifal.booknook.exception.ConflictException;
import br.edu.unifal.booknook.exception.NotFoundException;
import br.edu.unifal.booknook.repository.ThemeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ThemeService {

    private final ThemeRepository themes;

    public ThemeService(ThemeRepository themes) {
        this.themes = themes;
    }

    @Transactional(readOnly = true)
    public List<ThemeDto> findAll() {
        return themes.findAll(Sort.by("id")).stream().map(Mapper::toDto).toList();
    }

    public ThemeDto create(ThemeRequest request) {
        String name = checkName(request, null);
        return Mapper.toDto(themes.save(new Theme(name)));
    }

    public ThemeDto update(Long id, ThemeRequest request) {
        Theme theme = themes.findById(id).orElseThrow(() -> new NotFoundException("Theme", id));
        theme.setName(checkName(request, id));
        return Mapper.toDto(theme);
    }

    /** Name required and unique ignoring case (409 when it already exists). */
    private String checkName(ThemeRequest request, Long currentId) {
        Errors errors = new Errors();
        if (Errors.isBlank(request.name())) {
            errors.add("name", "Enter a theme name.");
        }
        errors.throwIfAny();
        String name = request.name().trim();
        themes.findFirstByNameIgnoreCase(name)
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new ConflictException("A theme named \"" + name + "\" already exists.");
                });
        return name;
    }
}
