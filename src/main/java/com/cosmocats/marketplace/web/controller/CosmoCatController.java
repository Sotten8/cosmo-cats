package com.cosmocats.marketplace.web.controller;

import com.cosmocats.marketplace.application.cosmocat.CosmoCatService;
import com.cosmocats.marketplace.web.dto.response.CosmoCatResponse;
import com.cosmocats.marketplace.web.mapper.CosmoCatMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cosmo-cats")
public class CosmoCatController {

    private final CosmoCatService cosmoCatService;
    private final CosmoCatMapper cosmoCatMapper;

    public CosmoCatController(CosmoCatService cosmoCatService, CosmoCatMapper cosmoCatMapper) {
        this.cosmoCatService = cosmoCatService;
        this.cosmoCatMapper = cosmoCatMapper;
    }

    @GetMapping
    public List<CosmoCatResponse> getCosmoCats() {
        return cosmoCatMapper.toCosmoCatDtos(cosmoCatService.getCosmoCats());
    }
}
