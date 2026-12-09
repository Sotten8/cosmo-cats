package com.cosmocats.marketplace.infrastructure.cosmocat;

import com.cosmocats.marketplace.domain.model.CosmoCat;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryCosmoCatRepositoryTest {

    @Test
    void findAllReturnsFixedCats() {
        assertThat(new InMemoryCosmoCatRepository().findAll())
                .extracting(CosmoCat::name)
                .containsExactly("Nebula", "Comet", "Orbit");
    }
}
