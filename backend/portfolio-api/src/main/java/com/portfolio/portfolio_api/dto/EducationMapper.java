package com.portfolio.portfolio_api.dto;

import com.portfolio.portfolio_api.dto.request.EducationRequest;
import com.portfolio.portfolio_api.dto.response.EducationResponse;
import com.portfolio.portfolio_api.entity.Education;

public class EducationMapper {

    public static Education toEntity(EducationRequest request) {
        Education education = new Education();
        updateEntity(education, request);
        return education;
    }

    public static void updateEntity(Education education, EducationRequest request) {
        education.setInstitution(request.institution().trim());
        education.setDegree(request.degree().trim());
        education.setSpecialization(request.specialization());
        education.setStartDate(request.startDate());
        education.setEndDate(request.endDate());
        education.setCurrentlyStudying(request.currentlyStudying());
        education.setGrade(request.grade());
        education.setDescription(request.description());
    }

    public static EducationResponse toResponse(Education education) {
        return new EducationResponse(
                education.getId(),
                education.getInstitution(),
                education.getDegree(),
                education.getSpecialization(),
                education.getStartDate(),
                education.getEndDate(),
                education.isCurrentlyStudying(),
                education.getGrade(),
                education.getDescription(),
                education.getCreatedAt(),
                education.getUpdatedAt()
        );
    }
}
