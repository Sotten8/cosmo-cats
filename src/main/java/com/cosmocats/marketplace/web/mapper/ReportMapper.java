package com.cosmocats.marketplace.web.mapper;

import com.cosmocats.marketplace.domain.model.ProductSales;
import com.cosmocats.marketplace.web.dto.response.ProductSalesResponse;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ReportMapper {

    ProductSalesResponse toProductSalesDto(ProductSales sales);

    List<ProductSalesResponse> toProductSalesDtos(List<ProductSales> sales);
}
