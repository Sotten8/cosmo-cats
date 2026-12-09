package com.cosmocats.marketplace.web.controller;

import com.cosmocats.marketplace.support.AbstractPostgresTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "feature.cosmoCats.enabled=false")
class CosmoCatFeatureDisabledIT extends AbstractPostgresTest {

    private static final String URL = "/api/v1/cosmo-cats";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void disabledFlagGives404Problem() throws Exception {
        mockMvc.perform(get(URL).with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://cosmo-cats.market/errors/feature-not-available"))
                .andExpect(jsonPath("$.detail").value("Feature 'cosmoCats' is not available"));
    }

    @Test
    void roleIsCheckedBeforeDisabledFlag() throws Exception {
        mockMvc.perform(get(URL).with(jwt().authorities(new SimpleGrantedAuthority("ROLE_SERVICE"))))
                .andExpect(status().isForbidden());
    }
}
