package com.portfolio.portfolio_api.service;

import com.portfolio.portfolio_api.dto.request.ProfileRequest;
import com.portfolio.portfolio_api.dto.response.ProfileResponse;

public interface ProfileService {

    /** Throws ResourceNotFoundException (404) until the admin has saved a profile. */
    ProfileResponse getProfile();

    /** Creates the profile the first time, updates it afterwards. */
    ProfileResponse saveProfile(ProfileRequest request);
}
