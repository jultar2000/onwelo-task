package com.onwelo.voting.dto;

public record VoterResponse(
        Long id,
        String pesel,
        String firstName,
        String lastName,
        String email,
        Boolean blocked
) {
}

