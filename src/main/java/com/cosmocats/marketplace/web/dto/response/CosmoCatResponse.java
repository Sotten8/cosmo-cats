package com.cosmocats.marketplace.web.dto.response;

import java.util.UUID;

public record CosmoCatResponse(
        UUID id,
        String name,
        String homePlanet
) {
}
