package com.cosmocats.marketplace.domain.repository;

import com.cosmocats.marketplace.domain.model.CosmoCat;

import java.util.List;

public interface CosmoCatRepository {

    List<CosmoCat> findAll();
}
