package br.edu.unifal.booknook.dto;

public record ReadingDto(Long id, Long bookId, String status, Integer yearRead, Integer monthRead,
                         Double grade, String recommendedBy, String priority, String notes) {
}
