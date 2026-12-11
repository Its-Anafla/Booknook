package br.edu.unifal.booknook.web;

import br.edu.unifal.booknook.dto.CountryDto;
import br.edu.unifal.booknook.service.CountryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/countries")
public class CountryController {

    private final CountryService service;

    public CountryController(CountryService service) {
        this.service = service;
    }

    @GetMapping
    public List<CountryDto> list() {
        return service.findAll();
    }
}
