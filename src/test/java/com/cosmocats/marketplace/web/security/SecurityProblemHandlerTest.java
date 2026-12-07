package com.cosmocats.marketplace.web.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;

import static org.assertj.core.api.Assertions.assertThat;

class SecurityProblemHandlerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final SecurityProblemHandler handler =
            new SecurityProblemHandler(objectMapper, "Bearer", "A valid bearer token is required.");
    private final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/products");
    private final MockHttpServletResponse response = new MockHttpServletResponse();

    @Test
    void missingAuthenticationBecomes401Problem() throws Exception {
        handler.commence(request, response, new BadCredentialsException("bad token"));

        JsonNode body = objectMapper.readTree(response.getContentAsByteArray());
        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        assertThat(response.getHeader("WWW-Authenticate")).isEqualTo("Bearer");
        assertThat(body.get("type").asText()).isEqualTo("https://cosmo-cats.market/errors/unauthorized");
        assertThat(body.get("detail").asText()).isEqualTo("A valid bearer token is required.");
        assertThat(body.get("instance").asText()).isEqualTo("/api/v1/products");
    }

    @Test
    void rejectedCredentialsBecome401Problem() throws Exception {
        handler.onAuthenticationFailure(request, response, new BadCredentialsException("bad token"));

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getHeader("WWW-Authenticate")).isEqualTo("Bearer");
    }

    @Test
    void credentialsThatCannotBeCheckedBecome503Problem() throws Exception {
        handler.onAuthenticationFailure(request, response, new AuthenticationServiceException("JWKS is down"));

        JsonNode body = objectMapper.readTree(response.getContentAsByteArray());
        assertThat(response.getStatus()).isEqualTo(503);
        assertThat(response.getContentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        assertThat(response.getHeader("WWW-Authenticate")).isNull();
        assertThat(body.get("type").asText()).isEqualTo("https://cosmo-cats.market/errors/authentication-unavailable");
        assertThat(body.get("instance").asText()).isEqualTo("/api/v1/products");
    }

    @Test
    void deniedAccessBecomes403Problem() throws Exception {
        handler.handle(request, response, new AccessDeniedException("no"));

        JsonNode body = objectMapper.readTree(response.getContentAsByteArray());
        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.getContentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        assertThat(body.get("type").asText()).isEqualTo("https://cosmo-cats.market/errors/forbidden");
        assertThat(body.get("status").asInt()).isEqualTo(403);
    }
}
