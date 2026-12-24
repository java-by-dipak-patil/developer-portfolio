package com.portfolio.portfolio_api.controller;

import com.portfolio.portfolio_api.dto.request.ProfileRequest;
import com.portfolio.portfolio_api.dto.response.ProfileResponse;
import com.portfolio.portfolio_api.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ProfileResponse getProfile() {
        return profileService.getProfile();
    }

    // PUT on a singleton resource: creates it the first time, replaces it afterwards
    @PutMapping
    public ProfileResponse saveProfile(@Valid @RequestBody ProfileRequest request) {
        return profileService.saveProfile(request);
    }
}
