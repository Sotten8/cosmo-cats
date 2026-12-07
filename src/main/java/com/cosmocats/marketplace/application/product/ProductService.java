package com.cosmocats.marketplace.application.product;

import com.cosmocats.marketplace.domain.common.PageResult;
import com.cosmocats.marketplace.domain.model.Product;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.UUID;

public interface ProductService {

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    PageResult<Product> findAll(int page, int size);

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    Product findById(UUID id);

    @PreAuthorize("hasRole('ADMIN')")
    Product create(CreateProductCommand command);

    @PreAuthorize("hasRole('ADMIN')")
    Product update(UUID id, UpdateProductCommand command);

    @PreAuthorize("hasRole('ADMIN')")
    void delete(UUID id);
}
