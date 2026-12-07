package com.cosmocats.marketplace.web.dto.response;

import java.util.UUID;

public record ProductSalesResponse(
        UUID productId,
        String productName,
        long totalQuantity
) {
}
