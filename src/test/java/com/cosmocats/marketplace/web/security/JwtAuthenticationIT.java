package com.cosmocats.marketplace.web.security;

import com.cosmocats.marketplace.support.AbstractPostgresTest;
import com.cosmocats.marketplace.support.TestJwts;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.util.Base64URL;
import com.nimbusds.jwt.PlainJWT;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.BeforeEach;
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

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class JwtAuthenticationIT extends AbstractPostgresTest {

    private static final String PRODUCTS = "/api/v1/products";
    private static final RSAKey KEY = TestJwts.newKey("test-key");
    private static final RSAKey FOREIGN_KEY = TestJwts.newKey("test-key");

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

    private final Instant now = Instant.now();

    @BeforeEach
    void publishJwks() {
        authServer.stubFor(WireMock.get(TestJwts.JWKS_PATH).willReturn(okJson(TestJwts.jwks(KEY))));
    }

    private ResultActions listProducts(String token) throws Exception {
        return mockMvc.perform(get(PRODUCTS)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }

    private ResultActions createProduct(String token, String name) throws Exception {
        return mockMvc.perform(post(PRODUCTS)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"%s","price":9.99,"currency":"GCR","stock":5,
                         "categoryId":"11111111-1111-1111-1111-111111111111"}""".formatted(name)));
    }

    private static void expectUnauthorizedProblem(ResultActions result) throws Exception {
        result.andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                .andExpect(jsonPath("$.type").value("https://cosmo-cats.market/errors/unauthorized"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.instance").value(PRODUCTS));
    }

    @Test
    void requestWithoutTokenGets401Problem() throws Exception {
        expectUnauthorizedProblem(mockMvc.perform(get(PRODUCTS)));
    }

    @Test
    void userTokenSignedByAuthServerCanListProducts() throws Exception {
        listProducts(TestJwts.sign(KEY, TestJwts.claims(now, "USER").build()))
                .andExpect(status().isOk());
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() throws Exception {
        expectUnauthorizedProblem(listProducts(TestJwts.sign(FOREIGN_KEY, TestJwts.claims(now, "USER").build())));
    }

    @Test
    void expiredTokenIsRejected() throws Exception {
        Instant twoHoursAgo = now.minus(Duration.ofHours(2));

        expectUnauthorizedProblem(listProducts(TestJwts.sign(KEY, TestJwts.claims(twoHoursAgo, "USER").build())));
    }

    @Test
    void tokenNotValidYetIsRejected() throws Exception {
        Date inOneHour = Date.from(now.plus(Duration.ofHours(1)));
        String token = TestJwts.sign(KEY, TestJwts.claims(now, "USER").notBeforeTime(inOneHour).build());

        expectUnauthorizedProblem(listProducts(token));
    }

    @Test
    void textThatIsNotJwtIsRejected() throws Exception {
        expectUnauthorizedProblem(listProducts("not-a-jwt"));
    }

    @Test
    void tokenWithoutExpiryIsRejected() throws Exception {
        String token = TestJwts.sign(KEY, TestJwts.claims(now, "USER").expirationTime(null).build());

        expectUnauthorizedProblem(listProducts(token));
    }

    @Test
    void tokenFromAnotherIssuerIsRejected() throws Exception {
        String token = TestJwts.sign(KEY, TestJwts.claims(now, "USER").issuer("https://evil.example").build());

        expectUnauthorizedProblem(listProducts(token));
    }

    @Test
    void tokenForAnotherAudienceIsRejected() throws Exception {
        String token = TestJwts.sign(KEY, TestJwts.claims(now, "USER").audience("other-service").build());

        expectUnauthorizedProblem(listProducts(token));
    }

    @Test
    void unsignedTokenIsRejected() throws Exception {
        String token = new PlainJWT(TestJwts.claims(now, "ADMIN").build()).serialize();

        expectUnauthorizedProblem(listProducts(token));
    }

    @Test
    void tokenSignedWithPublicKeyAsHmacSecretIsRejected() throws Exception {
        SignedJWT jwt = new SignedJWT(new JWSHeader.Builder(JWSAlgorithm.HS256).keyID(KEY.getKeyID()).build(),
                TestJwts.claims(now, "ADMIN").build());
        jwt.sign(new MACSigner(KEY.toPublicJWK().toJSONString().getBytes(StandardCharsets.UTF_8)));

        expectUnauthorizedProblem(listProducts(jwt.serialize()));
    }

    @Test
    void tokenWithRoleAddedAfterSigningIsRejected() throws Exception {
        String[] userToken = TestJwts.sign(KEY, TestJwts.claims(now, "USER").build()).split("\\.");
        String adminPayload = Base64URL.encode(TestJwts.claims(now, "ADMIN").build().toString()).toString();

        expectUnauthorizedProblem(listProducts(userToken[0] + "." + adminPayload + "." + userToken[2]));
    }

    @Test
    void tokenWithoutRolesIsAuthenticatedButForbidden() throws Exception {
        listProducts(TestJwts.sign(KEY, TestJwts.claims(now).build()))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://cosmo-cats.market/errors/forbidden"));
    }

    @Test
    void userCannotCreateProduct() throws Exception {
        createProduct(TestJwts.sign(KEY, TestJwts.claims(now, "USER").build()), "Forbidden Nebula Ball")
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://cosmo-cats.market/errors/forbidden"))
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void adminCanCreateProduct() throws Exception {
        createProduct(TestJwts.sign(KEY, TestJwts.claims(now, "ADMIN").build()), "Admin Nebula Ball")
                .andExpect(status().isCreated());
    }
}
