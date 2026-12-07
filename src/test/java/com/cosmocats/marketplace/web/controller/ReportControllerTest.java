package com.cosmocats.marketplace.web.controller;

import com.cosmocats.marketplace.application.report.ReportService;
import com.cosmocats.marketplace.domain.model.ProductSales;
import com.cosmocats.marketplace.web.mapper.ReportMapperImpl;
import com.cosmocats.marketplace.web.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;

import static com.cosmocats.marketplace.support.TestData.PRODUCT_ID;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = ReportController.class, properties =
        "cosmo.security.api-key.sha256-hashes=17b44f51f177ea093a876f9aa73501ef7f81fb391923e4641afd978e9d79ae49")
@Import({ReportMapperImpl.class, SecurityConfig.class})
class ReportControllerTest {

    private static final String URL = "/api/v1/reports/top-selling-products";
    private static final String API_KEY = "test-report-key";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReportService reportService;

    private static MockHttpServletRequestBuilder report() {
        return get(URL).header("X-API-KEY", API_KEY);
    }

    @Test
    void returnsTopSellingProducts() throws Exception {
        when(reportService.topSellingProducts(3)).thenReturn(List.of(new ProductSales(PRODUCT_ID, "Yarn", 7)));

        mockMvc.perform(report().param("limit", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productId").value(PRODUCT_ID.toString()))
                .andExpect(jsonPath("$[0].productName").value("Yarn"))
                .andExpect(jsonPath("$[0].totalQuantity").value(7));
    }

    @Test
    void usesTenAsDefaultLimit() throws Exception {
        when(reportService.topSellingProducts(10)).thenReturn(List.of());

        mockMvc.perform(report())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void rejectsLimitBelowOne() throws Exception {
        mockMvc.perform(report().param("limit", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors[0].field").value("limit"));
        verifyNoInteractions(reportService);
    }

    @Test
    void rejectsLimitAboveHundred() throws Exception {
        mockMvc.perform(report().param("limit", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("limit"));
        verifyNoInteractions(reportService);
    }
}
