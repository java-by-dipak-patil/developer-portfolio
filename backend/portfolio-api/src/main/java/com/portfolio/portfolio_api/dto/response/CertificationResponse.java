package com.portfolio.portfolio_api.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CertificationResponse(
        Long id,
        String certificationName,
        String issuingOrganization,
        LocalDate issueDate,
        LocalDate expiryDate,
        // Calculated at read time: true once expiryDate has passed
        boolean expired,
        String credentialId,
        String credentialUrl,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
