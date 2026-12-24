package com.portfolio.portfolio_api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record ProjectRequest(

        @NotBlank(message = "Project title is required")
        @Size(max = 150, message = "Title cannot exceed 150 characters")
        String title,

        @Size(max = 2000, message = "Description cannot exceed 2000 characters")
        String description,

        @Size(max = 500, message = "Technologies cannot exceed 500 characters")
        String technologies,

        @URL(message = "GitHub URL must be a valid URL")
        @Size(max = 500, message = "GitHub URL cannot exceed 500 characters")
        String githubUrl,

        @URL(message = "Live URL must be a valid URL")
        @Size(max = 500, message = "Live URL cannot exceed 500 characters")
        String liveUrl,

        @URL(message = "Image URL must be a valid URL")
        @Size(max = 500, message = "Image URL cannot exceed 500 characters")
        String imageUrl
) {
}
