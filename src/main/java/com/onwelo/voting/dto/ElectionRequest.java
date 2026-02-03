package com.onwelo.voting.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.Set;

public record ElectionRequest(
        @NotBlank(message = "Nazwa wyborów jest wymagana")
        String name,
        String description,
        @NotNull(message = "Data rozpoczęcia jest wymagana")
        LocalDateTime startDate,
        @NotNull(message = "Data zakończenia jest wymagana")
        @Future(message = "Data zakończenia musi być w przyszłości")
        LocalDateTime endDate,
        Set<ElectionOptionRequest> options
) {
}
