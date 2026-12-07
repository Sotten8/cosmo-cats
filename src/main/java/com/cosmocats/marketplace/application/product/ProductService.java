package com.cosmocats.marketplace.application.product;

import com.cosmocats.marketplace.domain.common.PageResult;
import com.cosmocats.marketplace.domain.model.Product;

import java.util.UUID;

public interface ProductService {

    PageResult<Product> findAll(int page, int size);

    Product findById(UUID id);

    Product create(CreateProductCommand command);

    Product update(UUID id, UpdateProductCommand command);

    void delete(UUID id);
}
