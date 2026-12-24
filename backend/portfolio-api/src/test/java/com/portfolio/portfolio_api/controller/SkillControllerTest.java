package com.portfolio.portfolio_api.controller;

import com.portfolio.portfolio_api.dto.request.SkillRequest;
import com.portfolio.portfolio_api.entity.SkillCategory;
import com.portfolio.portfolio_api.exception.DuplicateResourceException;
import com.portfolio.portfolio_api.service.SkillService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer tests for /api/skills: request validation and error mapping, service mocked.
 */
@WebMvcTest(SkillController.class)
@AutoConfigureMockMvc(addFilters = false) // web-layer only; security is covered by SecurityIntegrationTest
class SkillControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SkillService skillService;

    @Test
    void missingRequiredFieldsReturn400WithAllFieldErrors() throws Exception {
        mockMvc.perform(post("/api/skills")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").value("Skill name is required"))
                .andExpect(jsonPath("$.fieldErrors.category").value("Category is required"))
                .andExpect(jsonPath("$.fieldErrors.proficiency").value("Proficiency is required"));

        verifyNoInteractions(skillService);
    }

    @Test
    void proficiencyOutOfRangeReturns400() throws Exception {
        mockMvc.perform(post("/api/skills")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Java", "category": "BACKEND", "proficiency": 6 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.proficiency").value("Proficiency must be between 1 and 5"));
    }

    @Test
    void unknownCategoryInBodyReturns400ListingAllowedValues() throws Exception {
        mockMvc.perform(post("/api/skills")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Cooking", "category": "KITCHEN", "proficiency": 3 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Invalid value 'KITCHEN' for field 'category'. "
                                + "Allowed: [BACKEND, FRONTEND, DATABASE, CLOUD, DEVOPS, TOOLS]"));
    }

    @Test
    void unknownCategoryInQueryReturns400() throws Exception {
        mockMvc.perform(get("/api/skills").param("category", "KITCHEN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value 'KITCHEN' for parameter 'category'"));
    }

    @Test
    void duplicateNameReturns409() throws Exception {
        when(skillService.createSkill(any(SkillRequest.class)))
                .thenThrow(new DuplicateResourceException("A skill named 'Java' already exists"));

        mockMvc.perform(post("/api/skills")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Java", "category": "BACKEND", "proficiency": 5 }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("A skill named 'Java' already exists"));
    }

    @Test
    void validRequestIsPassedToService() throws Exception {
        when(skillService.createSkill(new SkillRequest("Java", SkillCategory.BACKEND, 5, 4)))
                .thenReturn(null);

        mockMvc.perform(post("/api/skills")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Java", "category": "BACKEND", "proficiency": 5, "yearsOfExperience": 4 }
                                """))
                .andExpect(status().isCreated());
    }
}
