package com.cosmocats.marketplace.application.cosmocat;

import com.cosmocats.marketplace.domain.model.CosmoCat;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

public interface CosmoCatService {

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    List<CosmoCat> getCosmoCats();
}
