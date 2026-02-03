package com.onwelo.voting.dto;

import java.time.LocalDateTime;

public record VoteResponse(
        Long id,
        Long voterId,
        String voterName,
        Long electionId,
        String electionName,
        Long electionOptionId,
        String electionOptionName,
        LocalDateTime votedAt
) {
}
