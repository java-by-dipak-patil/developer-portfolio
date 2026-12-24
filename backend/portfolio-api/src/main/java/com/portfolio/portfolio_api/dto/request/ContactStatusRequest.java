package com.portfolio.portfolio_api.dto.request;

import com.portfolio.portfolio_api.entity.ContactStatus;
import jakarta.validation.constraints.NotNull;

public record ContactStatusRequest(

        @NotNull(message = "Status is required")
        ContactStatus status
) {
}
