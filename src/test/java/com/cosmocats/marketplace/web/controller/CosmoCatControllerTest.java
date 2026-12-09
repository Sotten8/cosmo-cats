package com.cosmocats.marketplace.web.controller;

import com.cosmocats.marketplace.application.cosmocat.CosmoCatService;
import com.cosmocats.marketplace.application.exception.FeatureNotAvailableException;
import com.cosmocats.marketplace.application.feature.Feature;
import com.cosmocats.marketplace.domain.model.CosmoCat;
import com.cosmocats.marketplace.web.mapper.CosmoCatMapperImpl;
import com.cosmocats.marketplace.web.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CosmoCatController.class)
@Import({CosmoCatMapperImpl.class, SecurityConfig.class})
class CosmoCatControllerTest {

    private static final String URL = "/api/v1/cosmo-cats";
    private static final UUID NEBULA_ID = UUID.fromString("c0000000-0000-0000-0000-000000000001");

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private CosmoCatService cosmoCatService;

    @Test
    void returnsCosmoCats() throws Exception {
        when(cosmoCatService.getCosmoCats()).thenReturn(List.of(new CosmoCat(NEBULA_ID, "Nebula", "Mars")));

        mockMvc.perform(get(URL).with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(NEBULA_ID.toString()))
                .andExpect(jsonPath("$[0].name").value("Nebula"))
                .andExpect(jsonPath("$[0].homePlanet").value("Mars"));
    }

    @Test
    void disabledFeatureGets404Problem() throws Exception {
        when(cosmoCatService.getCosmoCats()).thenThrow(new FeatureNotAvailableException(Feature.COSMO_CATS));

        mockMvc.perform(get(URL).with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://cosmo-cats.market/errors/feature-not-available"))
                .andExpect(jsonPath("$.title").value("Feature not available"))
                .andExpect(jsonPath("$.detail").value("Feature 'cosmoCats' is not available"))
                .andExpect(jsonPath("$.instance").value(URL));
    }

    @Test
    void requestWithoutTokenGets401() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isUnauthorized());
        verifyNoInteractions(cosmoCatService);
    }
}
