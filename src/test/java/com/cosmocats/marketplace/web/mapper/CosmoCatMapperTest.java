package com.cosmocats.marketplace.web.mapper;

import com.cosmocats.marketplace.domain.model.CosmoCat;
import com.cosmocats.marketplace.web.dto.response.CosmoCatResponse;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CosmoCatMapperTest {

    private static final UUID NEBULA_ID = UUID.fromString("c0000000-0000-0000-0000-000000000001");
    private static final UUID COMET_ID = UUID.fromString("c0000000-0000-0000-0000-000000000002");

    private final CosmoCatMapper mapper = new CosmoCatMapperImpl();

    @Test
    void mapsCosmoCatToResponse() {
        CosmoCatResponse response = mapper.toCosmoCatDto(new CosmoCat(NEBULA_ID, "Nebula", "Mars"));

        assertThat(response).isEqualTo(new CosmoCatResponse(NEBULA_ID, "Nebula", "Mars"));
    }

    @Test
    void mapsListKeepingOrder() {
        List<CosmoCatResponse> responses = mapper.toCosmoCatDtos(List.of(
                new CosmoCat(NEBULA_ID, "Nebula", "Mars"), new CosmoCat(COMET_ID, "Comet", "Europa")));

        assertThat(responses).extracting(CosmoCatResponse::name).containsExactly("Nebula", "Comet");
    }
}
