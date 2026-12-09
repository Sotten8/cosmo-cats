package com.cosmocats.marketplace.domain.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CosmoCatTest {

    private static final UUID ID = UUID.fromString("c0000000-0000-0000-0000-000000000001");

    @Test
    void createsCosmoCat() {
        CosmoCat cat = new CosmoCat(ID, "Nebula", "Mars");

        assertThat(cat.name()).isEqualTo("Nebula");
        assertThat(cat.homePlanet()).isEqualTo("Mars");
    }

    @Test
    void rejectsNullId() {
        assertThatThrownBy(() -> new CosmoCat(null, "Nebula", "Mars")).isInstanceOf(NullPointerException.class);
    }

    @Test
    void rejectsBlankName() {
        assertThatThrownBy(() -> new CosmoCat(ID, " ", "Mars")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CosmoCat(ID, null, "Mars")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsBlankHomePlanet() {
        assertThatThrownBy(() -> new CosmoCat(ID, "Nebula", " ")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CosmoCat(ID, "Nebula", null)).isInstanceOf(IllegalArgumentException.class);
    }
}
