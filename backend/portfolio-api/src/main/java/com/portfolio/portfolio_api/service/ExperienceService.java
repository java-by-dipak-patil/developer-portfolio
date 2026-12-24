package com.portfolio.portfolio_api.service;

import com.portfolio.portfolio_api.dto.request.ExperienceRequest;
import com.portfolio.portfolio_api.dto.response.ExperienceResponse;
import com.portfolio.portfolio_api.dto.response.PagedResponse;

public interface ExperienceService {

    PagedResponse<ExperienceResponse> getAllExperiences(
            int page,
            int size,
            String sortBy,
            String direction
    );

    ExperienceResponse getExperienceById(Long id);

    ExperienceResponse createExperience(ExperienceRequest request);

    ExperienceResponse updateExperience(Long id, ExperienceRequest request);

    void deleteExperience(Long id);
}
