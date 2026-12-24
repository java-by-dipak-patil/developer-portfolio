
package com.portfolio.portfolio_api.dto;

import com.portfolio.portfolio_api.dto.request.ProjectRequest;
import com.portfolio.portfolio_api.dto.response.ProjectResponse;
import com.portfolio.portfolio_api.entity.Project;

public class ProjectMapper {

    public static Project toEntity(ProjectRequest request) {
        Project project = new Project();
        project.setTitle(request.title());
        project.setDescription(request.description());
        project.setTechnologies(request.technologies());
        project.setGithubUrl(request.githubUrl());
        project.setLiveUrl(request.liveUrl());
        project.setImageUrl(request.imageUrl());

        return project;
    }

    public static ProjectResponse toResponse(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getTitle(),
                project.getDescription(),
                project.getTechnologies(),
                project.getGithubUrl(),
                project.getLiveUrl(),
                project.getImageUrl(),
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }
}
