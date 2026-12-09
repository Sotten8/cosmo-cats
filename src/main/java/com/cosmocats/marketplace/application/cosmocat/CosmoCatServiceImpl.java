package com.cosmocats.marketplace.application.cosmocat;

import com.cosmocats.marketplace.application.feature.Feature;
import com.cosmocats.marketplace.application.feature.FeatureToggle;
import com.cosmocats.marketplace.domain.model.CosmoCat;
import com.cosmocats.marketplace.domain.repository.CosmoCatRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CosmoCatServiceImpl implements CosmoCatService {

    private final CosmoCatRepository cosmoCats;

    public CosmoCatServiceImpl(CosmoCatRepository cosmoCats) {
        this.cosmoCats = cosmoCats;
    }

    @Override
    @FeatureToggle(Feature.COSMO_CATS)
    public List<CosmoCat> getCosmoCats() {
        return cosmoCats.findAll();
    }
}
