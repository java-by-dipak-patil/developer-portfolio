package com.portfolio.portfolio_api.service;

import com.portfolio.portfolio_api.dto.request.ProjectRequest;
import com.portfolio.portfolio_api.dto.response.PagedResponse;
import com.portfolio.portfolio_api.dto.response.ProjectResponse;

public interface ProjectService {

    PagedResponse<ProjectResponse> getAllProjects(
            int page,
            int size,
            String sortBy,
            String direction
    );

    ProjectResponse getProjectById(Long id);

    ProjectResponse createProject(ProjectRequest request);

    ProjectResponse updateProject(Long id, ProjectRequest request);

    void deleteProject(Long id);
}
