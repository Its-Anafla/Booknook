package br.edu.unifal.booknook.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/** One time the person read (or plans to read) a book. */
@Entity
public class Reading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(nullable = false)
    private String status;

    private Integer yearRead;

    /** Extension used by the frontend's monthly chart (not in seed.json). */
    private Integer monthRead;

    private Double grade;

    private String recommendedBy;

    private String priority;

    @Column(length = 4000)
    private String notes;

    protected Reading() {
    }

    public Reading(Book book) {
        this.book = book;
    }

    public void update(Book book, String status, Integer yearRead, Integer monthRead, Double grade,
                       String recommendedBy, String priority, String notes) {
        this.book = book;
        this.status = status;
        this.yearRead = yearRead;
        this.monthRead = monthRead;
        this.grade = grade;
        this.recommendedBy = recommendedBy;
        this.priority = priority;
        this.notes = notes;
    }

    public Long getId() { return id; }
    public Book getBook() { return book; }
    public String getStatus() { return status; }
    public Integer getYearRead() { return yearRead; }
    public Integer getMonthRead() { return monthRead; }
    public Double getGrade() { return grade; }
    public String getRecommendedBy() { return recommendedBy; }
    public String getPriority() { return priority; }
    public String getNotes() { return notes; }
}
