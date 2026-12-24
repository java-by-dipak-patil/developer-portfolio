package com.portfolio.portfolio_api.dto;

import com.portfolio.portfolio_api.dto.request.CertificationRequest;
import com.portfolio.portfolio_api.dto.response.CertificationResponse;
import com.portfolio.portfolio_api.entity.Certification;

import java.time.LocalDate;

public class CertificationMapper {

    public static Certification toEntity(CertificationRequest request) {
        Certification certification = new Certification();
        updateEntity(certification, request);
        return certification;
    }

    public static void updateEntity(Certification certification, CertificationRequest request) {
        certification.setCertificationName(request.certificationName().trim());
        certification.setIssuingOrganization(request.issuingOrganization().trim());
        certification.setIssueDate(request.issueDate());
        certification.setExpiryDate(request.expiryDate());
        certification.setCredentialId(request.credentialId());
        certification.setCredentialUrl(request.credentialUrl());
    }

    public static CertificationResponse toResponse(Certification certification) {
        LocalDate expiry = certification.getExpiryDate();
        return new CertificationResponse(
                certification.getId(),
                certification.getCertificationName(),
                certification.getIssuingOrganization(),
                certification.getIssueDate(),
                expiry,
                expiry != null && expiry.isBefore(LocalDate.now()),
                certification.getCredentialId(),
                certification.getCredentialUrl(),
                certification.getCreatedAt(),
                certification.getUpdatedAt()
        );
    }
}
