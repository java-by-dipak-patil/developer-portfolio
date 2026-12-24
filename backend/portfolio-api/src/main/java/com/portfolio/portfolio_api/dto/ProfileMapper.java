package com.portfolio.portfolio_api.dto;

import com.portfolio.portfolio_api.dto.request.ProfileRequest;
import com.portfolio.portfolio_api.dto.response.ProfileResponse;
import com.portfolio.portfolio_api.entity.Profile;

public class ProfileMapper {

    public static void updateEntity(Profile profile, ProfileRequest request) {
        profile.setFullName(request.fullName().trim());
        profile.setHeadline(request.headline().trim());
        profile.setBio(request.bio());
        profile.setLocation(request.location());
        profile.setEmail(request.email());
        profile.setPhotoUrl(request.photoUrl());
        profile.setResumeUrl(request.resumeUrl());
        profile.setGithubUrl(request.githubUrl());
        profile.setLinkedinUrl(request.linkedinUrl());
        profile.setWebsiteUrl(request.websiteUrl());
    }

    public static ProfileResponse toResponse(Profile profile) {
        return new ProfileResponse(
                profile.getFullName(),
                profile.getHeadline(),
                profile.getBio(),
                profile.getLocation(),
                profile.getEmail(),
                profile.getPhotoUrl(),
                profile.getResumeUrl(),
                profile.getGithubUrl(),
                profile.getLinkedinUrl(),
                profile.getWebsiteUrl(),
                profile.getUpdatedAt()
        );
    }
}
