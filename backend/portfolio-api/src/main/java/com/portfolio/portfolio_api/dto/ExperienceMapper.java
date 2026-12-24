package com.portfolio.portfolio_api.dto;

import com.portfolio.portfolio_api.dto.request.ExperienceRequest;
import com.portfolio.portfolio_api.dto.response.ExperienceResponse;
import com.portfolio.portfolio_api.entity.Experience;

public class ExperienceMapper {

    public static Experience toEntity(ExperienceRequest request) {
        Experience experience = new Experience();
        updateEntity(experience, request);
        return experience;
    }

    public static void updateEntity(Experience experience, ExperienceRequest request) {
        experience.setCompanyName(request.companyName().trim());
        experience.setJobTitle(request.jobTitle().trim());
        experience.setEmploymentType(request.employmentType());
        experience.setLocation(request.location());
        experience.setStartDate(request.startDate());
        experience.setEndDate(request.endDate());
        experience.setCurrentlyWorking(request.currentlyWorking());
        experience.setDescription(request.description());
        experience.setTechnologies(request.technologies());
    }

    public static ExperienceResponse toResponse(Experience experience) {
        return new ExperienceResponse(
                experience.getId(),
                experience.getCompanyName(),
                experience.getJobTitle(),
                experience.getEmploymentType(),
                experience.getLocation(),
                experience.getStartDate(),
                experience.getEndDate(),
                experience.isCurrentlyWorking(),
                experience.getDescription(),
                experience.getTechnologies(),
                experience.getCreatedAt(),
                experience.getUpdatedAt()
        );
    }
}
