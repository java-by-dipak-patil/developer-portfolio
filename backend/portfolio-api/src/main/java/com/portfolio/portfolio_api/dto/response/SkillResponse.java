package com.portfolio.portfolio_api.dto.response;

import com.portfolio.portfolio_api.entity.SkillCategory;

import java.time.LocalDateTime;

public record SkillResponse(
        Long id,
        String name,
        SkillCategory category,
        Integer proficiency,
        Integer yearsOfExperience,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
