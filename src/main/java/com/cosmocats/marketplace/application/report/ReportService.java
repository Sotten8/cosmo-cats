package com.cosmocats.marketplace.application.report;

import com.cosmocats.marketplace.domain.model.ProductSales;
import com.cosmocats.marketplace.domain.model.ProductSummary;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface ReportService {

    List<ProductSales> topSellingProducts(int limit);

    List<ProductSummary> affordableProducts(UUID categoryId, BigDecimal maxPrice);
}
