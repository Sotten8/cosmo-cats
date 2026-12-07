package com.cosmocats.marketplace.web.controller;

import com.cosmocats.marketplace.application.report.ReportService;
import com.cosmocats.marketplace.web.dto.response.ProductSalesResponse;
import com.cosmocats.marketplace.web.mapper.ReportMapper;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final ReportService reportService;
    private final ReportMapper reportMapper;

    public ReportController(ReportService reportService, ReportMapper reportMapper) {
        this.reportService = reportService;
        this.reportMapper = reportMapper;
    }

    @GetMapping("/top-selling-products")
    public List<ProductSalesResponse> topSellingProducts(
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int limit) {

        return reportMapper.toProductSalesDtos(reportService.topSellingProducts(limit));
    }
}
