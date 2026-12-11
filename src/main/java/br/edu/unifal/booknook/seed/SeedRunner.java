package br.edu.unifal.booknook.seed;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** On startup, loads seed.json only if the database is empty (first run, or after deleting data/). */
@Component
public class SeedRunner implements CommandLineRunner {

    private final SeedService seedService;

    public SeedRunner(SeedService seedService) {
        this.seedService = seedService;
    }

    @Override
    public void run(String... args) {
        if (seedService.isDatabaseEmpty()) {
            seedService.loadSeed();
        }
    }
}
