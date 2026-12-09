package com.cosmocats.marketplace.infrastructure.feature;

import com.cosmocats.marketplace.application.exception.FeatureNotAvailableException;
import com.cosmocats.marketplace.application.feature.FeatureToggle;
import com.cosmocats.marketplace.application.feature.FeatureToggleService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class FeatureToggleAspect {

    private final FeatureToggleService featureToggleService;

    public FeatureToggleAspect(FeatureToggleService featureToggleService) {
        this.featureToggleService = featureToggleService;
    }

    @Around("@annotation(featureToggle)")
    public Object checkFeature(ProceedingJoinPoint joinPoint, FeatureToggle featureToggle) throws Throwable {
        if (!featureToggleService.isEnabled(featureToggle.value())) {
            throw new FeatureNotAvailableException(featureToggle.value());
        }
        return joinPoint.proceed();
    }
}
