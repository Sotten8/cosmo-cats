package com.cosmocats.marketplace.application.delivery;

import org.springframework.security.access.prepost.PreAuthorize;

public interface DeliveryEstimateService {

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    DeliveryEstimate estimate(String destination);
}
