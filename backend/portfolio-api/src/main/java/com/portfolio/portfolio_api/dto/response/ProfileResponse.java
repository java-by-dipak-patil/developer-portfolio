package com.portfolio.portfolio_api.dto.response;

import java.time.LocalDateTime;

public record ProfileResponse(
        String fullName,
        String headline,
        String bio,
        String location,
        String email,
        String photoUrl,
        String resumeUrl,
        String githubUrl,
        String linkedinUrl,
        String websiteUrl,
        LocalDateTime updatedAt
) {
}
