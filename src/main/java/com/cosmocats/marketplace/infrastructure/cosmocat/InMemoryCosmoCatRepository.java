package com.cosmocats.marketplace.infrastructure.cosmocat;

import com.cosmocats.marketplace.domain.model.CosmoCat;
import com.cosmocats.marketplace.domain.repository.CosmoCatRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class InMemoryCosmoCatRepository implements CosmoCatRepository {

    private static final List<CosmoCat> COSMO_CATS = List.of(
            new CosmoCat(UUID.fromString("c0000000-0000-0000-0000-000000000001"), "Nebula", "Mars"),
            new CosmoCat(UUID.fromString("c0000000-0000-0000-0000-000000000002"), "Comet", "Europa"),
            new CosmoCat(UUID.fromString("c0000000-0000-0000-0000-000000000003"), "Orbit", "Titan"));

    @Override
    public List<CosmoCat> findAll() {
        return COSMO_CATS;
    }
}
