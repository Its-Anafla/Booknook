package br.edu.unifal.booknook.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import java.time.LocalDate;

@Entity
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    /** Nationality: optional, one country from the fixed list. */
    @ManyToOne(fetch = FetchType.LAZY)
    private Country country;

    private LocalDate birthDate;

    private LocalDate deathDate;

    protected Author() {
    }

    public Author(String name, Country country, LocalDate birthDate, LocalDate deathDate) {
        update(name, country, birthDate, deathDate);
    }

    public final void update(String name, Country country, LocalDate birthDate, LocalDate deathDate) {
        this.name = name;
        this.country = country;
        this.birthDate = birthDate;
        this.deathDate = deathDate;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Country getCountry() { return country; }
    public LocalDate getBirthDate() { return birthDate; }
    public LocalDate getDeathDate() { return deathDate; }
}
