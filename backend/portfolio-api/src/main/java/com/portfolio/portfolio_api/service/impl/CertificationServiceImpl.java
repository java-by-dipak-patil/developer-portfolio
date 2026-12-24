package com.portfolio.portfolio_api.service.impl;

import com.portfolio.portfolio_api.dto.CertificationMapper;
import com.portfolio.portfolio_api.dto.request.CertificationRequest;
import com.portfolio.portfolio_api.dto.response.CertificationResponse;
import com.portfolio.portfolio_api.dto.response.PagedResponse;
import com.portfolio.portfolio_api.entity.Certification;
import com.portfolio.portfolio_api.exception.ResourceNotFoundException;
import com.portfolio.portfolio_api.repository.CertificationRepository;
import com.portfolio.portfolio_api.service.CertificationService;
import com.portfolio.portfolio_api.util.PageRequestFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CertificationServiceImpl implements CertificationService {

    private static final List<String> ALLOWED_SORT_FIELDS =
            List.of("id", "certificationName", "issuingOrganization", "issueDate", "expiryDate", "createdAt");

    private final CertificationRepository certificationRepository;

    public CertificationServiceImpl(CertificationRepository certificationRepository) {
        this.certificationRepository = certificationRepository;
    }

    @Override
    public PagedResponse<CertificationResponse> getAllCertifications(
            int page,
            int size,
            String sortBy,
            String direction) {

        Pageable pageable = PageRequestFactory.create(page, size, sortBy, direction, ALLOWED_SORT_FIELDS);

        return PagedResponse.from(certificationRepository.findAll(pageable)
                .map(CertificationMapper::toResponse));
    }

    @Override
    public CertificationResponse getCertificationById(Long id) {
        return CertificationMapper.toResponse(findCertification(id));
    }

    @Override
    public CertificationResponse createCertification(CertificationRequest request) {
        Certification certification = CertificationMapper.toEntity(request);
        return CertificationMapper.toResponse(certificationRepository.save(certification));
    }

    @Override
    public CertificationResponse updateCertification(Long id, CertificationRequest request) {
        Certification existing = findCertification(id);
        CertificationMapper.updateEntity(existing, request);
        return CertificationMapper.toResponse(certificationRepository.save(existing));
    }

    @Override
    public void deleteCertification(Long id) {
        certificationRepository.delete(findCertification(id));
    }

    private Certification findCertification(Long id) {
        return certificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Certification not found with id: " + id));
    }
}
