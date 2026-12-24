
package com.portfolio.portfolio_api.service.impl;

import com.portfolio.portfolio_api.dto.ProjectMapper;
import com.portfolio.portfolio_api.dto.request.ProjectRequest;
import com.portfolio.portfolio_api.dto.response.PagedResponse;
import com.portfolio.portfolio_api.dto.response.ProjectResponse;
import com.portfolio.portfolio_api.entity.Project;
import com.portfolio.portfolio_api.exception.InvalidRequestException;
import com.portfolio.portfolio_api.exception.ResourceNotFoundException;
import com.portfolio.portfolio_api.repository.ProjectRepository;
import com.portfolio.portfolio_api.service.ProjectService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final List<String> ALLOWED_SORT_FIELDS = List.of("id", "title", "createdAt");

    private final ProjectRepository projectRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Override
    public PagedResponse<ProjectResponse> getAllProjects(
            int page,
            int size,
            String sortBy,
            String direction) {

        validatePagination(page, size, sortBy, direction);

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<ProjectResponse> projects = projectRepository.findAll(pageable)
                .map(ProjectMapper::toResponse);

        return PagedResponse.from(projects);
    }

    private void validatePagination(int page, int size, String sortBy, String direction) {
        if (page < 0) {
            throw new InvalidRequestException("Page must be 0 or greater");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new InvalidRequestException("Size must be between 1 and " + MAX_PAGE_SIZE);
        }
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new InvalidRequestException(
                    "Invalid sort field '" + sortBy + "'. Allowed: " + ALLOWED_SORT_FIELDS);
        }
        if (!direction.equalsIgnoreCase("asc") && !direction.equalsIgnoreCase("desc")) {
            throw new InvalidRequestException("Direction must be 'asc' or 'desc'");
        }
    }


    @Override
    public ProjectResponse getProjectById(Long id) {
        Project project = findProject(id);
        return ProjectMapper.toResponse(project);
    }

    @Override
    public ProjectResponse createProject(ProjectRequest request) {
        Project project = ProjectMapper.toEntity(request);
        return ProjectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    public ProjectResponse updateProject(Long id, ProjectRequest request) {
        Project existing = findProject(id);

        existing.setTitle(request.title());
        existing.setDescription(request.description());
        existing.setTechnologies(request.technologies());
        existing.setGithubUrl(request.githubUrl());
        existing.setLiveUrl(request.liveUrl());
        existing.setImageUrl(request.imageUrl());

        return ProjectMapper.toResponse(projectRepository.save(existing));
    }

    @Override
    public void deleteProject(Long id) {
        Project existing = findProject(id);
        projectRepository.delete(existing);
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found with id: " + id));
    }
}
