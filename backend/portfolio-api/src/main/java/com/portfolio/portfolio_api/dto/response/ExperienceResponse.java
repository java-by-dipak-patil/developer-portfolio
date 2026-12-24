package com.portfolio.portfolio_api.dto.response;

import com.portfolio.portfolio_api.entity.EmploymentType;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ExperienceResponse(
        Long id,
        String companyName,
        String jobTitle,
        EmploymentType employmentType,
        String location,
        LocalDate startDate,
        LocalDate endDate,
        boolean currentlyWorking,
        String description,
        String technologies,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
