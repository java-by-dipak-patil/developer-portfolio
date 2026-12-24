package com.portfolio.portfolio_api.service.impl;

import com.portfolio.portfolio_api.dto.ProfileMapper;
import com.portfolio.portfolio_api.dto.request.ProfileRequest;
import com.portfolio.portfolio_api.dto.response.ProfileResponse;
import com.portfolio.portfolio_api.entity.Profile;
import com.portfolio.portfolio_api.exception.ResourceNotFoundException;
import com.portfolio.portfolio_api.repository.ProfileRepository;
import com.portfolio.portfolio_api.service.ProfileService;
import org.springframework.stereotype.Service;

@Service
public class ProfileServiceImpl implements ProfileService {

    private final ProfileRepository profileRepository;

    public ProfileServiceImpl(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Override
    public ProfileResponse getProfile() {
        return profileRepository.findById(Profile.SINGLETON_ID)
                .map(ProfileMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Profile has not been set up yet"));
    }

    @Override
    public ProfileResponse saveProfile(ProfileRequest request) {
        Profile profile = profileRepository.findById(Profile.SINGLETON_ID).orElseGet(Profile::new);
        ProfileMapper.updateEntity(profile, request);
        return ProfileMapper.toResponse(profileRepository.save(profile));
    }
}
