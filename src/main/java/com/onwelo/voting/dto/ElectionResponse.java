package com.onwelo.voting.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ElectionResponse(
        Long id,
        String name,
        String description,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Boolean active,
        LocalDateTime createdAt,
        List<ElectionOptionResponse> options
) {
}
