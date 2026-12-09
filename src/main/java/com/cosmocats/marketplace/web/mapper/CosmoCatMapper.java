package com.cosmocats.marketplace.web.mapper;

import com.cosmocats.marketplace.domain.model.CosmoCat;
import com.cosmocats.marketplace.web.dto.response.CosmoCatResponse;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CosmoCatMapper {

    CosmoCatResponse toCosmoCatDto(CosmoCat cosmoCat);

    List<CosmoCatResponse> toCosmoCatDtos(List<CosmoCat> cosmoCats);
}
