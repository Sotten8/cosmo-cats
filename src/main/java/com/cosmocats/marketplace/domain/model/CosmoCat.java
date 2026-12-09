package com.cosmocats.marketplace.domain.model;

import java.util.Objects;
import java.util.UUID;

public record CosmoCat(UUID id, String name, String homePlanet) {

    public CosmoCat {
        Objects.requireNonNull(id, "id must not be null");
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (homePlanet == null || homePlanet.isBlank()) {
            throw new IllegalArgumentException("homePlanet must not be blank");
        }
    }
}
