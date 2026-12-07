package com.cosmocats.marketplace.web.security;

import com.cosmocats.marketplace.support.AbstractPostgresTest;
import com.cosmocats.marketplace.support.TestJwts;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import com.nimbusds.jose.jwk.RSAKey;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class IdentityProviderDownIT extends AbstractPostgresTest {

    private static final RSAKey KEY = TestJwts.newKey("down-key");

    @RegisterExtension
    static WireMockExtension authServer = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @DynamicPropertySource
    static void jwkSetUri(DynamicPropertyRegistry registry) {
        registry.add("spring.security.oauth2.resourceserver.jwt.jwk-set-uri",
                () -> authServer.baseUrl() + TestJwts.JWKS_PATH);
    }

    @Autowired
    private MockMvc mockMvc;

    private ResultActions listProductsWithValidToken() throws Exception {
        String token = TestJwts.sign(KEY, TestJwts.claims(Instant.now(), "USER").build());
        return mockMvc.perform(get("/api/v1/products").header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }

    private static void expectUnavailableProblem(ResultActions result) throws Exception {
        result.andExpect(status().isServiceUnavailable())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://cosmo-cats.market/errors/authentication-unavailable"))
                .andExpect(jsonPath("$.status").value(503));
    }

    @Test
    void failingJwksGives503Problem() throws Exception {
        authServer.stubFor(WireMock.get(TestJwts.JWKS_PATH).willReturn(aResponse().withStatus(503)));

        expectUnavailableProblem(listProductsWithValidToken());
    }

    @Test
    void jwksSlowerThanTimeoutGives503Problem() throws Exception {
        authServer.stubFor(WireMock.get(TestJwts.JWKS_PATH)
                .willReturn(aResponse().withFixedDelay(3000).withBody(TestJwts.jwks(KEY))));

        expectUnavailableProblem(listProductsWithValidToken());
    }
}
