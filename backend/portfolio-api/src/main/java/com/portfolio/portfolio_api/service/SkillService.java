package com.portfolio.portfolio_api.service;

import com.portfolio.portfolio_api.dto.request.SkillRequest;
import com.portfolio.portfolio_api.dto.response.PagedResponse;
import com.portfolio.portfolio_api.dto.response.SkillResponse;
import com.portfolio.portfolio_api.entity.SkillCategory;

public interface SkillService {

    PagedResponse<SkillResponse> getAllSkills(
            SkillCategory category,
            int page,
            int size,
            String sortBy,
            String direction
    );

    SkillResponse getSkillById(Long id);

    SkillResponse createSkill(SkillRequest request);

    SkillResponse updateSkill(Long id, SkillRequest request);

    void deleteSkill(Long id);
}
