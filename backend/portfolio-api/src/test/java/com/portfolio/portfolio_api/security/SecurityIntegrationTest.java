package com.portfolio.portfolio_api.security;

import com.jayway.jsonpath.JsonPath;
import com.portfolio.portfolio_api.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Real authentication flow: no mocked users. Logs in with the test admin
 * (created by AdminUserInitializer from src/test/resources/config/application.properties)
 * and checks which endpoints are public and which need an ADMIN token.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class SecurityIntegrationTest {

    private static final String SKILL_JSON = """
            { "name": "Security Test Skill", "category": "TOOLS", "proficiency": 3 }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Autowired
    private JwtDecoder jwtDecoder;

    @Test
    void publicCanReadPortfolioContentWithoutToken() throws Exception {
        for (String path : List.of("/api/projects", "/api/skills", "/api/experience",
                "/api/education", "/api/certifications")) {
            mockMvc.perform(get(path)).andExpect(status().isOk());
        }
        mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    @Test
    void writesWithoutTokenReturn401InStandardErrorFormat() throws Exception {
        mockMvc.perform(post("/api/skills").contentType(MediaType.APPLICATION_JSON).content(SKILL_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Authentication is required to access this resource"))
                .andExpect(jsonPath("$.path").value("/api/skills"));

        mockMvc.perform(delete("/api/projects/1")).andExpect(status().isUnauthorized());
    }

    @Test
    void contactInboxIsAdminOnlyButSubmittingIsPublic() throws Exception {
        mockMvc.perform(get("/api/contact")).andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/contact")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Visitor", "email": "visitor@example.com", "message": "Hello from the public!" }
                                """)
                        .with(request -> {
                            request.setRemoteAddr("10.99.0.1");
                            return request;
                        }))
                .andExpect(status().isAccepted());
    }

    @Test
    void adminLogsInAndUsesTokenForWrites() throws Exception {
        String login = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "username": "test-admin", "password": "test-admin-password-123" }
                                """)
                        .with(fromIp("10.99.0.2")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(3600))
                .andReturn().getResponse().getContentAsString();

        String token = JsonPath.read(login, "$.accessToken");
        assertThat(token.split("\\.")).hasSize(3); // header.payload.signature
        assertThat(jwtDecoder.decode(token).getClaimAsStringList(JwtTokenService.ROLES_CLAIM))
                .containsExactly("ADMIN");

        String created = mockMvc.perform(post("/api/skills")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SKILL_JSON))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        long id = ((Number) JsonPath.read(created, "$.id")).longValue();
        mockMvc.perform(delete("/api/skills/{id}", id).header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/contact").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void wrongPasswordAndUnknownUserGetTheSame401() throws Exception {
        for (String body : List.of(
                "{ \"username\": \"test-admin\", \"password\": \"wrong-password\" }",
                "{ \"username\": \"nobody\", \"password\": \"whatever-password\" }")) {
            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body)
                            .with(fromIp("10.99.0.3")))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("Invalid username or password"));
        }
    }

    @Test
    void loginIsRateLimitedPerClient() throws Exception {
        String wrong = "{ \"username\": \"test-admin\", \"password\": \"wrong-password\" }";
        for (int i = 0; i < 10; i++) {
            mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(wrong)
                    .with(fromIp("10.99.0.4"))).andExpect(status().isUnauthorized());
        }
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(wrong)
                        .with(fromIp("10.99.0.4")))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.message").value("Too many login attempts. Please try again later."));
    }

    @Test
    void tamperedExpiredAndRoleLessTokensAreRejected() throws Exception {
        // Signature no longer matches the payload
        String valid = token(Instant.now().plusSeconds(600), List.of("ADMIN"), "portfolio-api");
        String tampered = valid.substring(0, valid.length() - 4) + "AAAA";
        mockMvc.perform(withToken(post("/api/skills"), tampered)).andExpect(status().isUnauthorized());

        // Correctly signed, but expired
        String expired = token(Instant.now().minusSeconds(60), List.of("ADMIN"), "portfolio-api");
        mockMvc.perform(withToken(post("/api/skills"), expired)).andExpect(status().isUnauthorized());

        // Correctly signed, but from another issuer
        String foreign = token(Instant.now().plusSeconds(600), List.of("ADMIN"), "someone-else");
        mockMvc.perform(withToken(post("/api/skills"), foreign)).andExpect(status().isUnauthorized());

        // Valid token without the ADMIN role -> authenticated but forbidden
        String noRole = token(Instant.now().plusSeconds(600), List.of(), "portfolio-api");
        mockMvc.perform(withToken(post("/api/skills"), noRole))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    private MockHttpServletRequestBuilder withToken(MockHttpServletRequestBuilder request, String token) {
        return request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(SKILL_JSON);
    }

    private String token(Instant expiresAt, List<String> roles, String issuer) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject("test-admin")
                .issuedAt(expiresAt.minusSeconds(3600))
                .expiresAt(expiresAt)
                .claim(JwtTokenService.ROLES_CLAIM, roles)
                .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor fromIp(String ip) {
        return request -> {
            request.setRemoteAddr(ip);
            return request;
        };
    }
}
