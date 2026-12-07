package com.cosmocats.marketplace.web.security;

import com.cosmocats.marketplace.support.AbstractPostgresTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("no-auth")
class NoAuthProfileIT extends AbstractPostgresTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void productsAreOpenWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/products")).andExpect(status().isOk());
    }

    @Test
    void catalogCanBeChangedWithoutToken() throws Exception {
        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"No Auth Nebula Ball","price":9.99,"currency":"GCR","stock":5,
                                 "categoryId":"11111111-1111-1111-1111-111111111111"}"""))
                .andExpect(status().isCreated());
    }

    @Test
    void reportsAreOpenWithoutApiKey() throws Exception {
        mockMvc.perform(get("/api/v1/reports/top-selling-products")).andExpect(status().isOk());
    }
}
