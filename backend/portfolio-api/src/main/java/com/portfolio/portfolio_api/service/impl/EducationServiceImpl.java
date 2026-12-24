package com.portfolio.portfolio_api.service.impl;

import com.portfolio.portfolio_api.dto.EducationMapper;
import com.portfolio.portfolio_api.dto.request.EducationRequest;
import com.portfolio.portfolio_api.dto.response.EducationResponse;
import com.portfolio.portfolio_api.dto.response.PagedResponse;
import com.portfolio.portfolio_api.entity.Education;
import com.portfolio.portfolio_api.exception.ResourceNotFoundException;
import com.portfolio.portfolio_api.repository.EducationRepository;
import com.portfolio.portfolio_api.service.EducationService;
import com.portfolio.portfolio_api.util.PageRequestFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EducationServiceImpl implements EducationService {

    private static final List<String> ALLOWED_SORT_FIELDS =
            List.of("id", "institution", "degree", "startDate", "endDate", "createdAt");

    private final EducationRepository educationRepository;

    public EducationServiceImpl(EducationRepository educationRepository) {
        this.educationRepository = educationRepository;
    }

    @Override
    public PagedResponse<EducationResponse> getAllEducations(
            int page,
            int size,
            String sortBy,
            String direction) {

        Pageable pageable = PageRequestFactory.create(page, size, sortBy, direction, ALLOWED_SORT_FIELDS);

        return PagedResponse.from(educationRepository.findAll(pageable)
                .map(EducationMapper::toResponse));
    }

    @Override
    public EducationResponse getEducationById(Long id) {
        return EducationMapper.toResponse(findEducation(id));
    }

    @Override
    public EducationResponse createEducation(EducationRequest request) {
        Education education = EducationMapper.toEntity(request);
        return EducationMapper.toResponse(educationRepository.save(education));
    }

    @Override
    public EducationResponse updateEducation(Long id, EducationRequest request) {
        Education existing = findEducation(id);
        EducationMapper.updateEntity(existing, request);
        return EducationMapper.toResponse(educationRepository.save(existing));
    }

    @Override
    public void deleteEducation(Long id) {
        educationRepository.delete(findEducation(id));
    }

    private Education findEducation(Long id) {
        return educationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Education not found with id: " + id));
    }
}
