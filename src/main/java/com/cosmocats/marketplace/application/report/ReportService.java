package com.cosmocats.marketplace.application.report;

import com.cosmocats.marketplace.domain.model.ProductSales;
import com.cosmocats.marketplace.domain.model.ProductSummary;
import org.springframework.security.access.prepost.PreAuthorize;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface ReportService {

    @PreAuthorize("hasAnyRole('SERVICE', 'ADMIN')")
    List<ProductSales> topSellingProducts(int limit);

    @PreAuthorize("hasAnyRole('SERVICE', 'ADMIN')")
    List<ProductSummary> affordableProducts(UUID categoryId, BigDecimal maxPrice);
}
