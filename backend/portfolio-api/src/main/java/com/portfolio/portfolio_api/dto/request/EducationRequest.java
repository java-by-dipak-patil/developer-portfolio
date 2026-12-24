package com.portfolio.portfolio_api.dto.request;

import com.portfolio.portfolio_api.validation.DateRange;
import com.portfolio.portfolio_api.validation.ValidDateRange;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@ValidDateRange(ongoingField = "currentlyStudying")
public record EducationRequest(

        @NotBlank(message = "Institution is required")
        @Size(max = 150, message = "Institution cannot exceed 150 characters")
        String institution,

        @NotBlank(message = "Degree is required")
        @Size(max = 150, message = "Degree cannot exceed 150 characters")
        String degree,

        @Size(max = 150, message = "Specialization cannot exceed 150 characters")
        String specialization,

        @NotNull(message = "Start date is required")
        @PastOrPresent(message = "Start date cannot be in the future")
        LocalDate startDate,

        // Still studying -> leave empty and set currentlyStudying (no future graduation dates).
        @PastOrPresent(message = "End date cannot be in the future")
        LocalDate endDate,

        // Boolean, not boolean: Jackson 3 rejects a missing value for a primitive. Omitted -> false.
        Boolean currentlyStudying,

        @Size(max = 50, message = "Grade cannot exceed 50 characters")
        String grade,

        @Size(max = 2000, message = "Description cannot exceed 2000 characters")
        String description
) implements DateRange {

    public EducationRequest {
        currentlyStudying = Boolean.TRUE.equals(currentlyStudying);
    }

    @Override
    public boolean ongoing() {
        return currentlyStudying;
    }
}
