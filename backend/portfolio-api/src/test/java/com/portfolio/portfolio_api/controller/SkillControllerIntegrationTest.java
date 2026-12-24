package com.portfolio.portfolio_api.controller;

import com.jayway.jsonpath.JsonPath;
import com.portfolio.portfolio_api.TestcontainersConfiguration;
import com.portfolio.portfolio_api.entity.Skill;
import com.portfolio.portfolio_api.entity.SkillCategory;
import com.portfolio.portfolio_api.repository.SkillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end tests for /api/skills against real PostgreSQL (Testcontainers),
 * including the V2 migration's constraints.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@WithMockUser(roles = "ADMIN") // these tests cover behaviour; SecurityIntegrationTest covers access rules
class SkillControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SkillRepository skillRepository;

    @BeforeEach
    void cleanDatabase() {
        skillRepository.deleteAll();
    }

    @Test
    void fullCrudLifecycle() throws Exception {
        String created = mockMvc.perform(post("/api/skills")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Java", "category": "BACKEND", "proficiency": 5, "yearsOfExperience": 4 }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Java"))
                .andExpect(jsonPath("$.category").value("BACKEND"))
                .andExpect(jsonPath("$.proficiency").value(5))
                .andReturn().getResponse().getContentAsString();

        long id = ((Number) JsonPath.read(created, "$.id")).longValue();
        String createdAt = JsonPath.read(created, "$.createdAt");

        mockMvc.perform(get("/api/skills/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.yearsOfExperience").value(4));

        mockMvc.perform(put("/api/skills/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Java", "category": "BACKEND", "proficiency": 4, "yearsOfExperience": 5 }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.proficiency").value(4))
                .andExpect(jsonPath("$.createdAt").value(createdAt));

        mockMvc.perform(delete("/api/skills/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/skills/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Skill not found with id: " + id));
    }

    @Test
    void duplicateNameIsRejectedCaseInsensitively() throws Exception {
        save("Java", SkillCategory.BACKEND, 5);

        mockMvc.perform(post("/api/skills")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "  JAVA ", "category": "BACKEND", "proficiency": 3 }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("A skill named 'JAVA' already exists"));

        assertThat(skillRepository.count()).isEqualTo(1);
    }

    @Test
    void renamingToAnExistingNameIsRejected() throws Exception {
        save("Java", SkillCategory.BACKEND, 5);
        Skill python = save("Python", SkillCategory.BACKEND, 3);

        mockMvc.perform(put("/api/skills/{id}", python.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "java", "category": "BACKEND", "proficiency": 3 }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void databaseUniqueIndexBlocksDuplicatesEvenWithoutTheServiceCheck() {
        save("Java", SkillCategory.BACKEND, 5);

        // Bypasses the service on purpose: proves the V2 unique index on LOWER(name) is the real guarantee.
        assertThatThrownBy(() -> save("JAVA", SkillCategory.BACKEND, 4))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void listFiltersByCategoryAndSorts() throws Exception {
        save("Java", SkillCategory.BACKEND, 5);
        save("Spring Boot", SkillCategory.BACKEND, 4);
        save("Angular", SkillCategory.FRONTEND, 3);

        mockMvc.perform(get("/api/skills")
                        .param("category", "BACKEND")
                        .param("sortBy", "proficiency")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].name").value("Spring Boot"))
                .andExpect(jsonPath("$.content[1].name").value("Java"));

        // Default sort: name ascending, all categories
        mockMvc.perform(get("/api/skills"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.content[0].name").value("Angular"));
    }

    @Test
    void corsAllowsTheAngularDevServerOnly() throws Exception {
        mockMvc.perform(options("/api/skills")
                        .header(HttpHeaders.ORIGIN, "http://localhost:4200")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:4200"));

        mockMvc.perform(options("/api/skills")
                        .header(HttpHeaders.ORIGIN, "https://evil.example.com")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isForbidden());
    }

    private Skill save(String name, SkillCategory category, int proficiency) {
        Skill skill = new Skill();
        skill.setName(name);
        skill.setCategory(category);
        skill.setProficiency(proficiency);
        return skillRepository.saveAndFlush(skill);
    }
}
