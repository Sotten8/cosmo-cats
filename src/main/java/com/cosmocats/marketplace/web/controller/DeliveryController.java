package com.cosmocats.marketplace.web.controller;

import com.cosmocats.marketplace.application.delivery.DeliveryEstimateService;
import com.cosmocats.marketplace.web.dto.response.DeliveryEstimateResponse;
import com.cosmocats.marketplace.web.mapper.DeliveryEstimateMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/v1/delivery-estimates")
public class DeliveryController {

    private final DeliveryEstimateService deliveryEstimateService;
    private final DeliveryEstimateMapper deliveryEstimateMapper;

    public DeliveryController(DeliveryEstimateService deliveryEstimateService,
                              DeliveryEstimateMapper deliveryEstimateMapper) {
        this.deliveryEstimateService = deliveryEstimateService;
        this.deliveryEstimateMapper = deliveryEstimateMapper;
    }

    @GetMapping
    public DeliveryEstimateResponse estimate(@RequestParam @NotBlank @Size(max = 50) String destination) {
        return deliveryEstimateMapper.toDeliveryEstimateDto(deliveryEstimateService.estimate(destination));
    }
}
