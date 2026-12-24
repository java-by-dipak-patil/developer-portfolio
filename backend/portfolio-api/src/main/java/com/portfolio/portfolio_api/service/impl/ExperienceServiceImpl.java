package com.portfolio.portfolio_api.service.impl;

import com.portfolio.portfolio_api.dto.ExperienceMapper;
import com.portfolio.portfolio_api.dto.request.ExperienceRequest;
import com.portfolio.portfolio_api.dto.response.ExperienceResponse;
import com.portfolio.portfolio_api.dto.response.PagedResponse;
import com.portfolio.portfolio_api.entity.Experience;
import com.portfolio.portfolio_api.exception.ResourceNotFoundException;
import com.portfolio.portfolio_api.repository.ExperienceRepository;
import com.portfolio.portfolio_api.service.ExperienceService;
import com.portfolio.portfolio_api.util.PageRequestFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExperienceServiceImpl implements ExperienceService {

    private static final List<String> ALLOWED_SORT_FIELDS =
            List.of("id", "companyName", "jobTitle", "startDate", "endDate", "createdAt");

    private final ExperienceRepository experienceRepository;

    public ExperienceServiceImpl(ExperienceRepository experienceRepository) {
        this.experienceRepository = experienceRepository;
    }

    @Override
    public PagedResponse<ExperienceResponse> getAllExperiences(
            int page,
            int size,
            String sortBy,
            String direction) {

        Pageable pageable = PageRequestFactory.create(page, size, sortBy, direction, ALLOWED_SORT_FIELDS);

        return PagedResponse.from(experienceRepository.findAll(pageable)
                .map(ExperienceMapper::toResponse));
    }

    @Override
    public ExperienceResponse getExperienceById(Long id) {
        return ExperienceMapper.toResponse(findExperience(id));
    }

    @Override
    public ExperienceResponse createExperience(ExperienceRequest request) {
        Experience experience = ExperienceMapper.toEntity(request);
        return ExperienceMapper.toResponse(experienceRepository.save(experience));
    }

    @Override
    public ExperienceResponse updateExperience(Long id, ExperienceRequest request) {
        Experience existing = findExperience(id);
        ExperienceMapper.updateEntity(existing, request);
        return ExperienceMapper.toResponse(experienceRepository.save(existing));
    }

    @Override
    public void deleteExperience(Long id) {
        experienceRepository.delete(findExperience(id));
    }

    private Experience findExperience(Long id) {
        return experienceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Experience not found with id: " + id));
    }
}
