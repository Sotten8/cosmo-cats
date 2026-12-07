package com.cosmocats.marketplace.web.security;

import com.cosmocats.marketplace.support.AbstractPostgresTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "cosmo.security.api-key.sha256-hashes="
        + "950190fed22ad317da5ddd47a05d1924e501c1bcb82baa5c4cf960f286f87c25,"
        + "4488f9cc137a75bce86545d0f1b42e1f1eaa94388db7dfea654649017a6b59d3")
@AutoConfigureMockMvc
class ApiKeyAuthenticationIT extends AbstractPostgresTest {

    private static final String REPORT = "/api/v1/reports/top-selling-products";
    private static final String OLD_KEY = "old-report-key";
    private static final String NEW_KEY = "new-report-key";

    @Autowired
    private MockMvc mockMvc;

    private static void expectUnauthorizedProblem(ResultActions result) throws Exception {
        result.andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "ApiKey header=\"X-API-KEY\""))
                .andExpect(jsonPath("$.type").value("https://cosmo-cats.market/errors/unauthorized"))
                .andExpect(jsonPath("$.detail").value("A valid API key is required in the X-API-KEY header."))
                .andExpect(jsonPath("$.instance").value(REPORT));
    }

    @Test
    void reportWithoutApiKeyGets401Problem() throws Exception {
        expectUnauthorizedProblem(mockMvc.perform(get(REPORT)));
    }

    @Test
    void reportWithWrongApiKeyGets401Problem() throws Exception {
        expectUnauthorizedProblem(mockMvc.perform(get(REPORT).header("X-API-KEY", "guessed-key")));
    }

    @Test
    void reportWithValidApiKeyIsReturned() throws Exception {
        mockMvc.perform(get(REPORT).header("X-API-KEY", NEW_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void oldKeyStillWorksDuringRotation() throws Exception {
        mockMvc.perform(get(REPORT).header("X-API-KEY", OLD_KEY))
                .andExpect(status().isOk());
    }

    @Test
    void bearerTokenDoesNotOpenReports() throws Exception {
        expectUnauthorizedProblem(mockMvc.perform(get(REPORT)
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))));
    }

    @Test
    void apiKeyDoesNotOpenProducts() throws Exception {
        mockMvc.perform(get("/api/v1/products").header("X-API-KEY", NEW_KEY))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"));
    }
}
