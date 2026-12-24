package com.portfolio.portfolio_api.controller;

import com.jayway.jsonpath.JsonPath;
import com.portfolio.portfolio_api.TestcontainersConfiguration;
import com.portfolio.portfolio_api.repository.CertificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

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
class CertificationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CertificationRepository certificationRepository;

    @BeforeEach
    void cleanDatabase() {
        certificationRepository.deleteAll();
    }

    @Test
    void fullCrudLifecycleWithExpiredFlag() throws Exception {
        String created = mockMvc.perform(post("/api/certifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "certificationName": "Oracle Certified Professional: Java SE 21 Developer",
                                  "issuingOrganization": "Oracle",
                                  "issueDate": "2024-03-15",
                                  "credentialId": "OCP-123",
                                  "credentialUrl": "https://example.com/verify/OCP-123"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.expiryDate").doesNotExist())
                .andExpect(jsonPath("$.expired").value(false))
                .andReturn().getResponse().getContentAsString();

        long id = ((Number) JsonPath.read(created, "$.id")).longValue();

        // Add an expiry date that has already passed -> expired = true
        mockMvc.perform(put("/api/certifications/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "certificationName": "Oracle Certified Professional: Java SE 21 Developer",
                                  "issuingOrganization": "Oracle",
                                  "issueDate": "2024-03-15",
                                  "expiryDate": "2025-03-15"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expired").value(true));

        mockMvc.perform(delete("/api/certifications/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/certifications/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void futureExpiryIsAllowedAndNotExpired() throws Exception {
        String future = LocalDate.now().plusYears(2).toString();
        mockMvc.perform(post("/api/certifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "certificationName": "AWS Certified Developer - Associate",
                                  "issuingOrganization": "Amazon Web Services",
                                  "issueDate": "2025-01-10",
                                  "expiryDate": "%s"
                                }
                                """.formatted(future)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.expiryDate").value(future))
                .andExpect(jsonPath("$.expired").value(false));
    }

    @Test
    void expiryBeforeIssueReturns400OnExpiryDateField() throws Exception {
        mockMvc.perform(post("/api/certifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "certificationName": "Cert", "issuingOrganization": "Org",
                                  "issueDate": "2024-05-01", "expiryDate": "2024-01-01"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.expiryDate").value("Expiry date cannot be before issue date"));
    }

    @Test
    void invalidCredentialUrlReturns400() throws Exception {
        mockMvc.perform(post("/api/certifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "certificationName": "Cert", "issuingOrganization": "Org",
                                  "issueDate": "2024-05-01", "credentialUrl": "not a url"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.credentialUrl").value("Credential URL must be a valid URL"));
    }
}
