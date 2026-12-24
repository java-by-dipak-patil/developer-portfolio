package com.portfolio.portfolio_api.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record EducationResponse(
        Long id,
        String institution,
        String degree,
        String specialization,
        LocalDate startDate,
        LocalDate endDate,
        boolean currentlyStudying,
        String grade,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
