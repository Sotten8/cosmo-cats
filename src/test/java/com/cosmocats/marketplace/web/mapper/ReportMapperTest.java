package com.cosmocats.marketplace.web.mapper;

import com.cosmocats.marketplace.domain.model.ProductSales;
import com.cosmocats.marketplace.web.dto.response.ProductSalesResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.cosmocats.marketplace.support.TestData.OTHER_PRODUCT_ID;
import static com.cosmocats.marketplace.support.TestData.PRODUCT_ID;
import static org.assertj.core.api.Assertions.assertThat;

class ReportMapperTest {

    private final ReportMapper mapper = new ReportMapperImpl();

    @Test
    void mapsProductSalesToResponse() {
        ProductSalesResponse response = mapper.toProductSalesDto(new ProductSales(PRODUCT_ID, "Yarn", 7));

        assertThat(response).isEqualTo(new ProductSalesResponse(PRODUCT_ID, "Yarn", 7));
    }

    @Test
    void mapsListKeepingOrder() {
        List<ProductSalesResponse> responses = mapper.toProductSalesDtos(List.of(
                new ProductSales(PRODUCT_ID, "Yarn", 7), new ProductSales(OTHER_PRODUCT_ID, "Milk", 4)));

        assertThat(responses).extracting(ProductSalesResponse::productName).containsExactly("Yarn", "Milk");
    }
}
