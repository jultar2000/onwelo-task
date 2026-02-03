package com.onwelo.voting.dto;

import jakarta.validation.constraints.NotBlank;

public record ElectionOptionRequest(
        @NotBlank(message = "Nazwa opcji jest wymagana")
        String name,
        String description
) {
}
