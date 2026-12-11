package br.edu.unifal.booknook.web;

import br.edu.unifal.booknook.dto.ThemeDto;
import br.edu.unifal.booknook.dto.ThemeRequest;
import br.edu.unifal.booknook.service.ThemeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/themes")
public class ThemeController {

    private final ThemeService service;

    public ThemeController(ThemeService service) {
        this.service = service;
    }

    @GetMapping
    public List<ThemeDto> list() {
        return service.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ThemeDto create(@Valid @RequestBody ThemeRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public ThemeDto update(@PathVariable Long id, @Valid @RequestBody ThemeRequest request) {
        return service.update(id, request);
    }
}
