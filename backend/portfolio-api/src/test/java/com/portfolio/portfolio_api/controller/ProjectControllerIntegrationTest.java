package com.portfolio.portfolio_api.controller;

import com.jayway.jsonpath.JsonPath;
import com.portfolio.portfolio_api.TestcontainersConfiguration;
import com.portfolio.portfolio_api.entity.Project;
import com.portfolio.portfolio_api.repository.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end tests: real HTTP layer, real service, real PostgreSQL (via Testcontainers).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@WithMockUser(roles = "ADMIN") // these tests cover behaviour; SecurityIntegrationTest covers access rules
class ProjectControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProjectRepository projectRepository;

    @BeforeEach
    void cleanDatabase() {
        projectRepository.deleteAll();
    }

    @Test
    void fullCrudLifecycle() throws Exception {
        // Create
        String created = mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Developer Portfolio",
                                  "technologies": "Java, Spring Boot",
                                  "githubUrl": "https://github.com/example/portfolio"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Developer Portfolio"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists())
                .andReturn().getResponse().getContentAsString();

        long id = ((Number) JsonPath.read(created, "$.id")).longValue();
        String createdAt = JsonPath.read(created, "$.createdAt");

        // Read
        mockMvc.perform(get("/api/projects/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Developer Portfolio"));

        // Update - createdAt must not change
        mockMvc.perform(put("/api/projects/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "title": "Developer Portfolio V2" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Developer Portfolio V2"))
                .andExpect(jsonPath("$.createdAt").value(createdAt));

        Project saved = projectRepository.findById(id).orElseThrow();
        assertThat(saved.getTitle()).isEqualTo("Developer Portfolio V2");
        assertThat(saved.getUpdatedAt()).isAfterOrEqualTo(saved.getCreatedAt());

        // Delete
        mockMvc.perform(delete("/api/projects/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/projects/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Project not found with id: " + id));

        assertThat(projectRepository.existsById(id)).isFalse();
    }

    @Test
    void listSupportsPaginationAndSorting() throws Exception {
        for (String title : new String[]{"Charlie", "Alpha", "Bravo"}) {
            Project project = new Project();
            project.setTitle(title);
            projectRepository.save(project);
        }

        mockMvc.perform(get("/api/projects")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sortBy", "title")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].title").value("Alpha"))
                .andExpect(jsonPath("$.content[1].title").value("Bravo"))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(false));

        mockMvc.perform(get("/api/projects")
                        .param("page", "1")
                        .param("size", "2")
                        .param("sortBy", "title")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Charlie"))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void updatingMissingProjectReturns404() throws Exception {
        mockMvc.perform(put("/api/projects/{id}", 999_999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"title\": \"Nope\" }"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deletingMissingProjectReturns404() throws Exception {
        mockMvc.perform(delete("/api/projects/{id}", 999_999))
                .andExpect(status().isNotFound());
    }
}
