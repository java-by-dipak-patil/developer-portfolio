package com.portfolio.portfolio_api.controller;

import com.jayway.jsonpath.JsonPath;
import com.portfolio.portfolio_api.TestcontainersConfiguration;
import com.portfolio.portfolio_api.entity.Education;
import com.portfolio.portfolio_api.repository.EducationRepository;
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

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@WithMockUser(roles = "ADMIN") // these tests cover behaviour; SecurityIntegrationTest covers access rules
class EducationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EducationRepository educationRepository;

    @BeforeEach
    void cleanDatabase() {
        educationRepository.deleteAll();
    }

    @Test
    void fullCrudLifecycle() throws Exception {
        String created = mockMvc.perform(post("/api/education")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "institution": "Savitribai Phule Pune University",
                                  "degree": "B.E.",
                                  "specialization": "Computer Engineering",
                                  "startDate": "2016-07-01",
                                  "endDate": "2020-06-30",
                                  "grade": "8.5 CGPA"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.degree").value("B.E."))
                .andExpect(jsonPath("$.currentlyStudying").value(false))
                .andExpect(jsonPath("$.grade").value("8.5 CGPA"))
                .andReturn().getResponse().getContentAsString();

        long id = ((Number) JsonPath.read(created, "$.id")).longValue();

        mockMvc.perform(put("/api/education/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "institution": "Savitribai Phule Pune University",
                                  "degree": "M.E.",
                                  "startDate": "2021-07-01",
                                  "currentlyStudying": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.degree").value("M.E."))
                .andExpect(jsonPath("$.endDate").doesNotExist())
                .andExpect(jsonPath("$.currentlyStudying").value(true));

        mockMvc.perform(delete("/api/education/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/education/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Education not found with id: " + id));
    }

    @Test
    void finishedEducationWithoutEndDateReturns400() throws Exception {
        mockMvc.perform(post("/api/education")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "institution": "MIT", "degree": "B.Sc", "startDate": "2016-07-01" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.endDate")
                        .value("End date is required when currentlyStudying is false"));
    }

    @Test
    void listIsNewestFirstByDefault() throws Exception {
        save("School", LocalDate.of(2010, 6, 1), LocalDate.of(2016, 5, 1), false);
        save("University", LocalDate.of(2016, 7, 1), LocalDate.of(2020, 6, 30), false);

        mockMvc.perform(get("/api/education"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].institution").value("University"))
                .andExpect(jsonPath("$.content[1].institution").value("School"));
    }

    @Test
    void databaseRejectsInconsistentDates() {
        assertThatThrownBy(() -> save("Bad", LocalDate.of(2020, 1, 1), LocalDate.of(2019, 1, 1), false))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> save("Bad", LocalDate.of(2020, 1, 1), LocalDate.of(2021, 1, 1), true))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private void save(String institution, LocalDate start, LocalDate end, boolean current) {
        Education education = new Education();
        education.setInstitution(institution);
        education.setDegree("Degree");
        education.setStartDate(start);
        education.setEndDate(end);
        education.setCurrentlyStudying(current);
        educationRepository.saveAndFlush(education);
    }
}
