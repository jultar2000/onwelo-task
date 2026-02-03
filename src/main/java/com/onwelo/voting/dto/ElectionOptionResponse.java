package com.onwelo.voting.dto;

public record ElectionOptionResponse(
        Long id,
        String name,
        String description,
        Long voteCount
) {
}
