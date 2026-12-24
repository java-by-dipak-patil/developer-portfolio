package com.portfolio.portfolio_api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record ProfileRequest(

        @NotBlank(message = "Full name is required")
        @Size(max = 100, message = "Full name cannot exceed 100 characters")
        String fullName,

        @NotBlank(message = "Headline is required")
        @Size(max = 150, message = "Headline cannot exceed 150 characters")
        String headline,

        @Size(max = 4000, message = "Bio cannot exceed 4000 characters")
        String bio,

        @Size(max = 100, message = "Location cannot exceed 100 characters")
        String location,

        @Email(message = "Email must be a valid email address")
        @Size(max = 254, message = "Email cannot exceed 254 characters")
        String email,

        @URL(message = "Photo URL must be a valid URL")
        @Size(max = 500, message = "Photo URL cannot exceed 500 characters")
        String photoUrl,

        @URL(message = "Resume URL must be a valid URL")
        @Size(max = 500, message = "Resume URL cannot exceed 500 characters")
        String resumeUrl,

        @URL(message = "GitHub URL must be a valid URL")
        @Size(max = 500, message = "GitHub URL cannot exceed 500 characters")
        String githubUrl,

        @URL(message = "LinkedIn URL must be a valid URL")
        @Size(max = 500, message = "LinkedIn URL cannot exceed 500 characters")
        String linkedinUrl,

        @URL(message = "Website URL must be a valid URL")
        @Size(max = 500, message = "Website URL cannot exceed 500 characters")
        String websiteUrl
) {
}
