package br.edu.unifal.booknook.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** Fixed list loaded from seed.json; the API never creates, edits or deletes countries. */
@Entity
public class Country {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    protected Country() {
    }

    public Country(String name) {
        this.name = name;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
}
