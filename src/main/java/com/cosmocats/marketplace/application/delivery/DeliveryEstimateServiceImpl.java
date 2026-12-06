package com.cosmocats.marketplace.application.delivery;

import org.springframework.stereotype.Service;

@Service
public class DeliveryEstimateServiceImpl implements DeliveryEstimateService {

    private final DeliveryEstimator deliveryEstimator;

    public DeliveryEstimateServiceImpl(DeliveryEstimator deliveryEstimator) {
        this.deliveryEstimator = deliveryEstimator;
    }

    @Override
    public DeliveryEstimate estimate(String destination) {
        return deliveryEstimator.estimate(destination);
    }
}
