package com.portfolio.portfolio_api.service;

import com.portfolio.portfolio_api.dto.request.EducationRequest;
import com.portfolio.portfolio_api.dto.response.EducationResponse;
import com.portfolio.portfolio_api.dto.response.PagedResponse;

public interface EducationService {

    PagedResponse<EducationResponse> getAllEducations(
            int page,
            int size,
            String sortBy,
            String direction
    );

    EducationResponse getEducationById(Long id);

    EducationResponse createEducation(EducationRequest request);

    EducationResponse updateEducation(Long id, EducationRequest request);

    void deleteEducation(Long id);
}
