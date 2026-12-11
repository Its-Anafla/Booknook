package br.edu.unifal.booknook.web;

import br.edu.unifal.booknook.seed.SeedService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** FR-07: delete all data and load seed.json again. Records come back with new IDs. */
@RestController
@RequestMapping("/api/reset")
public class ResetController {

    private final SeedService seedService;

    public ResetController(SeedService seedService) {
        this.seedService = seedService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reset() {
        seedService.resetAndLoad();
    }
}
