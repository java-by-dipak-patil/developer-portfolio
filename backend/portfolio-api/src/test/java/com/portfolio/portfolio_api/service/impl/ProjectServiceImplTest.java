package com.portfolio.portfolio_api.service.impl;

import com.portfolio.portfolio_api.dto.request.ProjectRequest;
import com.portfolio.portfolio_api.dto.response.PagedResponse;
import com.portfolio.portfolio_api.dto.response.ProjectResponse;
import com.portfolio.portfolio_api.entity.Project;
import com.portfolio.portfolio_api.exception.InvalidRequestException;
import com.portfolio.portfolio_api.exception.ResourceNotFoundException;
import com.portfolio.portfolio_api.repository.ProjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ProjectServiceImpl projectService;

    @Test
    void getAllProjectsBuildsPageableAndMapsResult() {
        Project project = new Project();
        project.setId(1L);
        project.setTitle("Portfolio");

        Pageable expectedPageable = PageRequest.of(1, 5, Sort.by("title").ascending());
        when(projectRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(project), expectedPageable, 6));

        PagedResponse<ProjectResponse> result = projectService.getAllProjects(1, 5, "title", "ASC");

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(projectRepository).findAll(captor.capture());
        assertThat(captor.getValue()).isEqualTo(expectedPageable);

        assertThat(result.content()).extracting(ProjectResponse::title).containsExactly("Portfolio");
        assertThat(result.page()).isEqualTo(1);
        assertThat(result.size()).isEqualTo(5);
        assertThat(result.totalElements()).isEqualTo(6);
        assertThat(result.totalPages()).isEqualTo(2);
        assertThat(result.first()).isFalse();
        assertThat(result.last()).isTrue();
    }

    @ParameterizedTest
    @CsvSource({
            "-1, 10,  createdAt, desc, Page must be 0 or greater",
            "0,  0,   createdAt, desc, Size must be between 1 and 100",
            "0,  101, createdAt, desc, Size must be between 1 and 100",
            "0,  10,  password,  desc, Invalid sort field 'password'",
            "0,  10,  createdAt, up,   Direction must be 'asc' or 'desc'"
    })
    void getAllProjectsRejectsInvalidParameters(
            int page, int size, String sortBy, String direction, String expectedMessage) {

        assertThatThrownBy(() -> projectService.getAllProjects(page, size, sortBy, direction))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining(expectedMessage);

        verifyNoInteractions(projectRepository);
    }

    @Test
    void getProjectByIdReturnsMappedProject() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project(1L, "Portfolio")));

        ProjectResponse result = projectService.getProjectById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.title()).isEqualTo("Portfolio");
    }

    @Test
    void getProjectByIdThrowsWhenMissing() {
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.getProjectById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Project not found with id: 99");
    }

    @Test
    void createProjectMapsRequestAndSaves() {
        ProjectRequest request = new ProjectRequest(
                "Portfolio", "desc", "Java", "https://github.com/x", null, null);
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> {
            Project toSave = invocation.getArgument(0);
            toSave.setId(5L);
            return toSave;
        });

        ProjectResponse result = projectService.createProject(request);

        ArgumentCaptor<Project> captor = ArgumentCaptor.forClass(Project.class);
        verify(projectRepository).save(captor.capture());
        assertThat(captor.getValue().getTitle()).isEqualTo("Portfolio");
        assertThat(captor.getValue().getGithubUrl()).isEqualTo("https://github.com/x");
        assertThat(result.id()).isEqualTo(5L);
    }

    @Test
    void updateProjectOverwritesFields() {
        Project existing = project(1L, "Old title");
        existing.setDescription("Old description");
        when(projectRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(projectRepository.save(existing)).thenReturn(existing);

        ProjectRequest request = new ProjectRequest("New title", null, "Java", null, null, null);
        ProjectResponse result = projectService.updateProject(1L, request);

        assertThat(result.title()).isEqualTo("New title");
        assertThat(existing.getDescription()).isNull();
        assertThat(existing.getTechnologies()).isEqualTo("Java");
    }

    @Test
    void updateProjectThrowsWhenMissing() {
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.updateProject(
                99L, new ProjectRequest("Title", null, null, null, null, null)))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(projectRepository, never()).save(any());
    }

    @Test
    void deleteProjectDeletesExisting() {
        Project existing = project(1L, "Portfolio");
        when(projectRepository.findById(1L)).thenReturn(Optional.of(existing));

        projectService.deleteProject(1L);

        verify(projectRepository).delete(existing);
    }

    @Test
    void deleteProjectThrowsWhenMissing() {
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.deleteProject(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(projectRepository, never()).delete(any());
    }

    private static Project project(Long id, String title) {
        Project project = new Project();
        project.setId(id);
        project.setTitle(title);
        return project;
    }
}
