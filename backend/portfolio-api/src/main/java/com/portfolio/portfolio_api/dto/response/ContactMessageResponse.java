package com.portfolio.portfolio_api.dto.response;

import com.portfolio.portfolio_api.entity.ContactStatus;

import java.time.LocalDateTime;

public record ContactMessageResponse(
        Long id,
        String name,
        String email,
        String subject,
        String message,
        ContactStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
