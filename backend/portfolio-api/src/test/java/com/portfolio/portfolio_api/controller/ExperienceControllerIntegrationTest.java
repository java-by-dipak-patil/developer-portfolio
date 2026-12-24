package com.portfolio.portfolio_api.controller;

import com.jayway.jsonpath.JsonPath;
import com.portfolio.portfolio_api.TestcontainersConfiguration;
import com.portfolio.portfolio_api.entity.EmploymentType;
import com.portfolio.portfolio_api.entity.Experience;
import com.portfolio.portfolio_api.repository.ExperienceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end tests for /api/experience against real PostgreSQL (Testcontainers),
 * including request validation and the V3 migration's CHECK constraints.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@WithMockUser(roles = "ADMIN") // these tests cover behaviour; SecurityIntegrationTest covers access rules
class ExperienceControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ExperienceRepository experienceRepository;

    @BeforeEach
    void cleanDatabase() {
        experienceRepository.deleteAll();
    }

    @Test
    void fullCrudLifecycleFromCurrentToFinishedJob() throws Exception {
        String created = mockMvc.perform(post("/api/experience")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "companyName": "Acme Corp",
                                  "jobTitle": "Java Developer",
                                  "employmentType": "FULL_TIME",
                                  "location": "Pune, India",
                                  "startDate": "2022-01-10",
                                  "currentlyWorking": true,
                                  "description": "Built REST APIs with Spring Boot.",
                                  "technologies": "Java, Spring Boot, PostgreSQL"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.startDate").value("2022-01-10"))
                .andExpect(jsonPath("$.endDate").doesNotExist())
                .andExpect(jsonPath("$.currentlyWorking").value(true))
                .andReturn().getResponse().getContentAsString();

        long id = ((Number) JsonPath.read(created, "$.id")).longValue();

        mockMvc.perform(get("/api/experience/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employmentType").value("FULL_TIME"));

        // Leaving the job: end date set, no longer current
        mockMvc.perform(put("/api/experience/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "companyName": "Acme Corp",
                                  "jobTitle": "Senior Java Developer",
                                  "employmentType": "FULL_TIME",
                                  "startDate": "2022-01-10",
                                  "endDate": "2024-06-30",
                                  "currentlyWorking": false
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobTitle").value("Senior Java Developer"))
                .andExpect(jsonPath("$.endDate").value("2024-06-30"))
                .andExpect(jsonPath("$.currentlyWorking").value(false));

        mockMvc.perform(delete("/api/experience/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/experience/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Experience not found with id: " + id));
    }

    @Test
    void endDateBeforeStartDateReturns400OnEndDateField() throws Exception {
        mockMvc.perform(post("/api/experience")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "companyName": "Acme", "jobTitle": "Dev", "employmentType": "CONTRACT",
                                  "startDate": "2023-05-01", "endDate": "2023-01-01", "currentlyWorking": false
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.endDate").value("End date cannot be before start date"));
    }

    @Test
    void currentJobWithEndDateReturns400() throws Exception {
        mockMvc.perform(post("/api/experience")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "companyName": "Acme", "jobTitle": "Dev", "employmentType": "FULL_TIME",
                                  "startDate": "2023-05-01", "endDate": "2024-01-01", "currentlyWorking": true
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.endDate")
                        .value("End date must be empty when currentlyWorking is true"));
    }

    @Test
    void missingFieldsAreAllReported() throws Exception {
        mockMvc.perform(post("/api/experience")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.companyName").value("Company name is required"))
                .andExpect(jsonPath("$.fieldErrors.jobTitle").value("Job title is required"))
                .andExpect(jsonPath("$.fieldErrors.employmentType").value("Employment type is required"))
                .andExpect(jsonPath("$.fieldErrors.startDate").value("Start date is required"));
    }

    @Test
    void omittedCurrentlyWorkingDefaultsToFalse() throws Exception {
        mockMvc.perform(post("/api/experience")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "companyName": "Acme", "jobTitle": "Dev", "employmentType": "INTERNSHIP",
                                  "startDate": "2021-06-01", "endDate": "2021-08-31"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.currentlyWorking").value(false));
    }

    @Test
    void invalidDateFormatReturns400NamingTheField() throws Exception {
        mockMvc.perform(post("/api/experience")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "companyName": "Acme", "jobTitle": "Dev", "employmentType": "FULL_TIME",
                                  "startDate": "2023-13-45", "currentlyWorking": true
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value '2023-13-45' for field 'startDate'"));
    }

    @Test
    void listIsNewestFirstByDefault() throws Exception {
        save("Old Co", LocalDate.of(2018, 1, 1), LocalDate.of(2020, 1, 1), false);
        save("Current Co", LocalDate.of(2023, 1, 1), null, true);
        save("Middle Co", LocalDate.of(2020, 2, 1), LocalDate.of(2022, 12, 31), false);

        mockMvc.perform(get("/api/experience"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.content[0].companyName").value("Current Co"))
                .andExpect(jsonPath("$.content[1].companyName").value("Middle Co"))
                .andExpect(jsonPath("$.content[2].companyName").value("Old Co"));
    }

    @Test
    void databaseRejectsInconsistentDatesEvenWithoutValidation() {
        // Bypasses Bean Validation on purpose: proves the V3 CHECK constraints are the last line of defence.
        assertThatThrownBy(() -> save("Bad Co", LocalDate.of(2023, 1, 1), LocalDate.of(2022, 1, 1), false))
                .isInstanceOf(DataIntegrityViolationException.class);

        assertThatThrownBy(() -> save("Bad Co", LocalDate.of(2023, 1, 1), LocalDate.of(2024, 1, 1), true))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private void save(String company, LocalDate start, LocalDate end, boolean current) {
        Experience experience = new Experience();
        experience.setCompanyName(company);
        experience.setJobTitle("Developer");
        experience.setEmploymentType(EmploymentType.FULL_TIME);
        experience.setStartDate(start);
        experience.setEndDate(end);
        experience.setCurrentlyWorking(current);
        experienceRepository.saveAndFlush(experience);
    }
}
