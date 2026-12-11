package br.edu.unifal.booknook.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record BookRequest(
        @NotBlank(message = "Title is required.") String title,
        List<Long> authorIds,
        Integer publicationYear,
        String form,
        String mode,
        String content,
        List<Long> themeIds) {
}
