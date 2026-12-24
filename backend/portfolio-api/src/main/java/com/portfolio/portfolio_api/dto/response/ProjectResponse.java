
package com.portfolio.portfolio_api.dto.response;

import java.time.LocalDateTime;

public record ProjectResponse(
        Long id,
        String title,
        String description,
        String technologies,
        String githubUrl,
        String liveUrl,
        String imageUrl,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
