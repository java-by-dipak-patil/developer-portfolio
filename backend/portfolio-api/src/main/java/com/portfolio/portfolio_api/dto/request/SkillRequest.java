package com.portfolio.portfolio_api.dto.request;

import com.portfolio.portfolio_api.entity.SkillCategory;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SkillRequest(

        @NotBlank(message = "Skill name is required")
        @Size(max = 100, message = "Skill name cannot exceed 100 characters")
        String name,

        @NotNull(message = "Category is required")
        SkillCategory category,

        @NotNull(message = "Proficiency is required")
        @Min(value = 1, message = "Proficiency must be between 1 and 5")
        @Max(value = 5, message = "Proficiency must be between 1 and 5")
        Integer proficiency,

        @Min(value = 0, message = "Years of experience cannot be negative")
        @Max(value = 50, message = "Years of experience cannot exceed 50")
        Integer yearsOfExperience
) {
}
