package br.edu.unifal.booknook.dto;

import jakarta.validation.constraints.NotBlank;

public record ThemeRequest(
        @NotBlank(message = "Enter a theme name.") String name) {
}
