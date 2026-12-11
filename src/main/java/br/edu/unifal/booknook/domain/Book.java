package br.edu.unifal.booknook.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderColumn;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    /** Zero or more authors, kept in the order the user chose them. */
    @ManyToMany
    @JoinTable(name = "book_author",
            joinColumns = @JoinColumn(name = "book_id"),
            inverseJoinColumns = @JoinColumn(name = "author_id"))
    @OrderColumn(name = "position")
    private List<Author> authors = new ArrayList<>();

    /** Negative = BC; never 0. */
    private Integer publicationYear;

    private String form;

    private String mode;

    private String content;

    @ManyToMany
    @JoinTable(name = "book_theme",
            joinColumns = @JoinColumn(name = "book_id"),
            inverseJoinColumns = @JoinColumn(name = "theme_id"))
    @OrderColumn(name = "position")
    private List<Theme> themes = new ArrayList<>();

    protected Book() {
    }

    public Book(String title) {
        this.title = title;
    }

    public void update(String title, List<Author> authors, Integer publicationYear,
                       String form, String mode, String content, List<Theme> themes) {
        this.title = title;
        this.authors.clear();
        this.authors.addAll(authors);
        this.publicationYear = publicationYear;
        this.form = form;
        this.mode = mode;
        this.content = content;
        this.themes.clear();
        this.themes.addAll(themes);
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public List<Author> getAuthors() { return authors; }
    public Integer getPublicationYear() { return publicationYear; }
    public String getForm() { return form; }
    public String getMode() { return mode; }
    public String getContent() { return content; }
    public List<Theme> getThemes() { return themes; }
}
