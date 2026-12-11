package br.edu.unifal.booknook.service;

import java.util.List;

/** Controlled values (Section 4). One spelling each, same as the frontend's strings.js and seed.json. */
public final class Vocabulary {

    private Vocabulary() {
    }

    public static final List<String> FORMS = List.of(
            "Novel", "Novella", "Short Story", "Short Story Collection", "Play",
            "Essay", "Treatise", "Diary", "Graphic Novel");

    public static final List<String> MODES = List.of("Prose", "Drama", "Poetry", "Sequential Art");

    public static final List<String> CONTENTS = List.of("Fiction", "Non-fiction");

    public static final String WANT_TO_READ = "Want to read";
    public static final String READING = "Reading";
    public static final String PAUSED = "Paused";
    public static final String READ = "Read";
    public static final String ABANDONED = "Abandoned";

    public static final List<String> STATUSES = List.of(WANT_TO_READ, READING, PAUSED, READ, ABANDONED);

    public static final List<String> PRIORITIES = List.of("Low", "Medium", "High");

    /** Year read and grade are only allowed for these statuses. */
    public static boolean allowsYearAndGrade(String status) {
        return READ.equals(status) || ABANDONED.equals(status);
    }
}
