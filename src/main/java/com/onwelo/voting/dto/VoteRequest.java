package com.onwelo.voting.dto;

import jakarta.validation.constraints.NotNull;

public record VoteRequest(
        @NotNull(message = "ID wyborcy jest wymagane")
        Long voterId,
        @NotNull(message = "ID opcji wyborczej jest wymagane")
        Long electionOptionId
) {
}
