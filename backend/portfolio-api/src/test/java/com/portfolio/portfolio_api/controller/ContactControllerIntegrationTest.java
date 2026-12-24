package com.portfolio.portfolio_api.controller;

import com.portfolio.portfolio_api.TestcontainersConfiguration;
import com.portfolio.portfolio_api.entity.ContactMessage;
import com.portfolio.portfolio_api.entity.ContactStatus;
import com.portfolio.portfolio_api.repository.ContactMessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@WithMockUser(roles = "ADMIN") // these tests cover behaviour; SecurityIntegrationTest covers access rules
class ContactControllerIntegrationTest {

    private static final String VALID_MESSAGE = """
            {
              "name": "Recruiter",
              "email": "recruiter@example.com",
              "subject": "Java role",
              "message": "Hi, I'd like to talk about a backend position."
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ContactMessageRepository contactMessageRepository;

    // Each test uses its own fake client IP so rate limits don't leak between tests.
    private String clientIp;

    @BeforeEach
    void setUp() {
        contactMessageRepository.deleteAll();
        clientIp = "10.0." + (UUID.randomUUID().hashCode() & 0xff) + "." + (UUID.randomUUID().hashCode() & 0xff);
    }

    @Test
    void submitStoresMessageAsNewAndRevealsNothing() throws Exception {
        mockMvc.perform(contactPost(VALID_MESSAGE))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message").value("Thanks for reaching out! I'll get back to you soon."))
                .andExpect(jsonPath("$.id").doesNotExist());

        assertThat(contactMessageRepository.findAll())
                .singleElement()
                .satisfies(m -> {
                    assertThat(m.getEmail()).isEqualTo("recruiter@example.com");
                    assertThat(m.getStatus()).isEqualTo(ContactStatus.NEW);
                });
    }

    @Test
    void honeypotSubmissionLooksSuccessfulButIsNotStored() throws Exception {
        mockMvc.perform(contactPost("""
                        {
                          "name": "Bot", "email": "bot@spam.example", "message": "Buy cheap followers now!!!",
                          "website": "https://spam.example"
                        }
                        """))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message").value("Thanks for reaching out! I'll get back to you soon."));

        assertThat(contactMessageRepository.count()).isZero();
    }

    @Test
    void invalidEmailAndShortMessageReturn400() throws Exception {
        mockMvc.perform(contactPost("""
                        { "name": "X", "email": "not-an-email", "message": "hi" }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").value("Email must be a valid email address"))
                .andExpect(jsonPath("$.fieldErrors.message")
                        .value("Message must be between 10 and 5000 characters"));
    }

    @Test
    void sixthSubmissionWithinAnHourIsRateLimited() throws Exception {
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(contactPost(VALID_MESSAGE)).andExpect(status().isAccepted());
        }

        mockMvc.perform(contactPost(VALID_MESSAGE))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists(HttpHeaders.RETRY_AFTER))
                .andExpect(jsonPath("$.status").value(429))
                .andExpect(jsonPath("$.message").value("Too many messages. Please try again later."));

        assertThat(contactMessageRepository.count()).isEqualTo(5);
    }

    @Test
    void adminCanListFilterUpdateStatusAndDelete() throws Exception {
        ContactMessage first = save("First");
        save("Second");

        mockMvc.perform(patch("/api/contact/{id}/status", first.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"status\": \"READ\" }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("READ"));

        mockMvc.perform(get("/api/contact").param("status", "NEW"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Second"));

        mockMvc.perform(patch("/api/contact/{id}/status", first.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"status\": \"DELETED\" }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Invalid value 'DELETED' for field 'status'. Allowed: [NEW, READ, ARCHIVED]"));

        mockMvc.perform(delete("/api/contact/{id}", first.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/contact/{id}", first.getId()))
                .andExpect(status().isNotFound());
    }

    private MockHttpServletRequestBuilder contactPost(String body) {
        return post("/api/contact")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
                .with(request -> {
                    request.setRemoteAddr(clientIp);
                    return request;
                });
    }

    private ContactMessage save(String name) {
        ContactMessage message = new ContactMessage();
        message.setName(name);
        message.setEmail(name.toLowerCase() + "@example.com");
        message.setMessage("A message long enough to be valid.");
        return contactMessageRepository.saveAndFlush(message);
    }
}
