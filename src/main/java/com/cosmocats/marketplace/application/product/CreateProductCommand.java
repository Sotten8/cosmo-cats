package com.cosmocats.marketplace.application.product;

import com.cosmocats.marketplace.domain.model.Money;

import java.util.UUID;

public record CreateProductCommand(
        String name,
        String description,
        Money price,
        int stock,
        UUID categoryId,
        String sellerEmail
) {
}
