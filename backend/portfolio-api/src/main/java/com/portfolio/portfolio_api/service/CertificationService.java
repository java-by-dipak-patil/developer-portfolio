package com.portfolio.portfolio_api.service;

import com.portfolio.portfolio_api.dto.request.CertificationRequest;
import com.portfolio.portfolio_api.dto.response.CertificationResponse;
import com.portfolio.portfolio_api.dto.response.PagedResponse;

public interface CertificationService {

    PagedResponse<CertificationResponse> getAllCertifications(
            int page,
            int size,
            String sortBy,
            String direction
    );

    CertificationResponse getCertificationById(Long id);

    CertificationResponse createCertification(CertificationRequest request);

    CertificationResponse updateCertification(Long id, CertificationRequest request);

    void deleteCertification(Long id);
}
