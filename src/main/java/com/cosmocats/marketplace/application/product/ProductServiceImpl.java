package com.cosmocats.marketplace.application.product;

import com.cosmocats.marketplace.domain.common.PageResult;
import com.cosmocats.marketplace.domain.exception.CategoryNotFoundException;
import com.cosmocats.marketplace.domain.exception.ProductNotFoundException;
import com.cosmocats.marketplace.domain.model.Product;
import com.cosmocats.marketplace.domain.repository.CategoryRepository;
import com.cosmocats.marketplace.domain.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository products;
    private final CategoryRepository categories;
    private final Clock clock;

    public ProductServiceImpl(ProductRepository products, CategoryRepository categories, Clock clock) {
        this.products = products;
        this.categories = categories;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<Product> findAll(int page, int size) {
        return products.findAll(page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public Product findById(UUID id) {
        return products.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Override
    public Product create(CreateProductCommand command) {
        ensureCategoryExists(command.categoryId());
        Product product = new Product(
                UUID.randomUUID(),
                command.name(),
                command.description(),
                command.price(),
                command.stock(),
                command.categoryId(),
                command.sellerEmail(),
                clock.instant());
        return products.save(product);
    }

    @Override
    public Product update(UUID id, UpdateProductCommand command) {
        Product existing = findById(id);
        ensureCategoryExists(command.categoryId());
        Product updated = new Product(
                id,
                command.name(),
                command.description(),
                command.price(),
                command.stock(),
                command.categoryId(),
                command.sellerEmail(),
                existing.createdAt());
        return products.save(updated);
    }

    @Override
    public void delete(UUID id) {
        if (!products.deleteById(id)) {
            throw new ProductNotFoundException(id);
        }
    }

    private void ensureCategoryExists(UUID categoryId) {
        if (!categories.existsById(categoryId)) {
            throw new CategoryNotFoundException(categoryId);
        }
    }
}
