package com.portfolio.portfolio_api.dto.request;

import com.portfolio.portfolio_api.validation.DateRange;
import com.portfolio.portfolio_api.validation.ValidDateRange;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDate;

@ValidDateRange(startField = "issueDate", endField = "expiryDate")
public record CertificationRequest(

        @NotBlank(message = "Certification name is required")
        @Size(max = 200, message = "Certification name cannot exceed 200 characters")
        String certificationName,

        @NotBlank(message = "Issuing organization is required")
        @Size(max = 150, message = "Issuing organization cannot exceed 150 characters")
        String issuingOrganization,

        @NotNull(message = "Issue date is required")
        @PastOrPresent(message = "Issue date cannot be in the future")
        LocalDate issueDate,

        // Optional, and may be in the future (certification still valid)
        LocalDate expiryDate,

        @Size(max = 100, message = "Credential ID cannot exceed 100 characters")
        String credentialId,

        @URL(message = "Credential URL must be a valid URL")
        @Size(max = 500, message = "Credential URL cannot exceed 500 characters")
        String credentialUrl
) implements DateRange {

    @Override
    public LocalDate startDate() {
        return issueDate;
    }

    @Override
    public LocalDate endDate() {
        return expiryDate;
    }
}
