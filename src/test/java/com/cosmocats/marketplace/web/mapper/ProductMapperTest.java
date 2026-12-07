package com.cosmocats.marketplace.web.mapper;

import com.cosmocats.marketplace.application.product.CreateProductCommand;
import com.cosmocats.marketplace.application.product.UpdateProductCommand;
import com.cosmocats.marketplace.domain.common.PageResult;
import com.cosmocats.marketplace.domain.model.Product;
import com.cosmocats.marketplace.web.dto.request.CreateProductRequest;
import com.cosmocats.marketplace.web.dto.request.UpdateProductRequest;
import com.cosmocats.marketplace.web.dto.response.PageResponse;
import com.cosmocats.marketplace.web.dto.response.ProductResponse;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static com.cosmocats.marketplace.support.TestData.TOYS;
import static com.cosmocats.marketplace.support.TestData.gcr;
import static com.cosmocats.marketplace.support.TestData.product;
import static org.assertj.core.api.Assertions.assertThat;

class ProductMapperTest {

    private final ProductMapperImpl mapper = new ProductMapperImpl();

    @Test
    void mapsProductToResponseFlatteningMoney() {
        Product product = product();

        ProductResponse dto = mapper.toProductDto(product);

        assertThat(dto.id()).isEqualTo(product.id());
        assertThat(dto.name()).isEqualTo(product.name());
        assertThat(dto.description()).isEqualTo(product.description());
        assertThat(dto.price()).isEqualTo(new BigDecimal("19.99"));
        assertThat(dto.currency()).isEqualTo("GCR");
        assertThat(dto.stock()).isEqualTo(product.stock());
        assertThat(dto.categoryId()).isEqualTo(product.categoryId());
        assertThat(dto.createdAt()).isEqualTo(product.createdAt());
    }

    @Test
    void mapsCreateRequestToCommand() {
        CreateProductRequest request = new CreateProductRequest("  Star Yarn  ", "desc",
                new BigDecimal("5"), "GCR", 3, TOYS, "a@b.com");

        CreateProductCommand command = mapper.toCreateProductCommand(request);

        assertThat(command.name()).isEqualTo("Star Yarn");
        assertThat(command.description()).isEqualTo("desc");
        assertThat(command.price()).isEqualTo(gcr("5.00"));
        assertThat(command.stock()).isEqualTo(3);
        assertThat(command.categoryId()).isEqualTo(TOYS);
        assertThat(command.sellerEmail()).isEqualTo("a@b.com");
    }

    @Test
    void mapsUpdateRequestToCommand() {
        UpdateProductRequest request = new UpdateProductRequest(" Comet Catnip ", null,
                new BigDecimal("12.00"), "GCR", 0, TOYS, null);

        UpdateProductCommand command = mapper.toUpdateProductCommand(request);

        assertThat(command.name()).isEqualTo("Comet Catnip");
        assertThat(command.price()).isEqualTo(gcr("12.00"));
        assertThat(command.stock()).isZero();
        assertThat(command.description()).isNull();
    }

    @Test
    void mapsPageResultToPageResponse() {
        Product product = product();
        PageResult<Product> page = new PageResult<>(List.of(product), 1, 2, 3);

        PageResponse<ProductResponse> response = mapper.toPageResponse(page);

        assertThat(response.content()).hasSize(1);
        assertThat(response.content().getFirst().id()).isEqualTo(product.id());
        assertThat(response.page()).isEqualTo(1);
        assertThat(response.size()).isEqualTo(2);
        assertThat(response.totalElements()).isEqualTo(3);
        assertThat(response.totalPages()).isEqualTo(2);
    }
}