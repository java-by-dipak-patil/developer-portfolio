package com.portfolio.portfolio_api.controller;

import com.portfolio.portfolio_api.TestcontainersConfiguration;
import com.portfolio.portfolio_api.repository.ProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ProfileControllerIntegrationTest {

    private static final String PROFILE_JSON = """
            {
              "fullName": "Dipak Hiwarkar",
              "headline": "Java Full Stack Developer",
              "bio": "I build REST APIs with Spring Boot.",
              "location": "Pune, India",
              "githubUrl": "https://github.com/java-by-dipak-patil"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDatabase() {
        profileRepository.deleteAll();
    }

    @Test
    @WithAnonymousUser
    void publicGetsFriendly404BeforeProfileExists() throws Exception {
        mockMvc.perform(get("/api/profile"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Profile has not been set up yet"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void putCreatesThenUpdatesTheSingleProfile() throws Exception {
        mockMvc.perform(put("/api/profile").contentType(MediaType.APPLICATION_JSON).content(PROFILE_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Dipak Hiwarkar"))
                .andExpect(jsonPath("$.headline").value("Java Full Stack Developer"));

        mockMvc.perform(put("/api/profile").contentType(MediaType.APPLICATION_JSON)
                        .content(PROFILE_JSON.replace("Java Full Stack Developer", "Senior Java Developer")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.headline").value("Senior Java Developer"));

        assertThat(profileRepository.count()).isEqualTo(1);

        mockMvc.perform(get("/api/profile").with(request -> request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.headline").value("Senior Java Developer"))
                .andExpect(jsonPath("$.location").value("Pune, India"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void invalidUrlAndMissingNameReturn400() throws Exception {
        mockMvc.perform(put("/api/profile").contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"headline\": \"Dev\", \"linkedinUrl\": \"not a url\" }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.fullName").value("Full name is required"))
                .andExpect(jsonPath("$.fieldErrors.linkedinUrl").value("LinkedIn URL must be a valid URL"));
    }

    @Test
    @WithAnonymousUser
    void updatingProfileRequiresAdmin() throws Exception {
        mockMvc.perform(put("/api/profile").contentType(MediaType.APPLICATION_JSON).content(PROFILE_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void databaseAllowsOnlyOneProfileRow() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO profile (id, full_name, headline, created_at) VALUES (2, 'Other', 'Other', now())"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
