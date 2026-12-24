package com.portfolio.portfolio_api.dto.request;

import com.portfolio.portfolio_api.entity.EmploymentType;
import com.portfolio.portfolio_api.validation.DateRange;
import com.portfolio.portfolio_api.validation.ValidDateRange;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@ValidDateRange(ongoingField = "currentlyWorking")
public record ExperienceRequest(

        @NotBlank(message = "Company name is required")
        @Size(max = 150, message = "Company name cannot exceed 150 characters")
        String companyName,

        @NotBlank(message = "Job title is required")
        @Size(max = 150, message = "Job title cannot exceed 150 characters")
        String jobTitle,

        @NotNull(message = "Employment type is required")
        EmploymentType employmentType,

        @Size(max = 150, message = "Location cannot exceed 150 characters")
        String location,

        @NotNull(message = "Start date is required")
        @PastOrPresent(message = "Start date cannot be in the future")
        LocalDate startDate,

        @PastOrPresent(message = "End date cannot be in the future")
        LocalDate endDate,

        // Boolean, not boolean: Jackson 3 rejects a missing value for a primitive.
        // Omitted in JSON -> false (see compact constructor).
        Boolean currentlyWorking,

        @Size(max = 4000, message = "Description cannot exceed 4000 characters")
        String description,

        @Size(max = 500, message = "Technologies cannot exceed 500 characters")
        String technologies
) implements DateRange {

    public ExperienceRequest {
        currentlyWorking = Boolean.TRUE.equals(currentlyWorking);
    }

    @Override
    public boolean ongoing() {
        return currentlyWorking;
    }
}
