package com.cosmocats.marketplace.application.feature;

public interface FeatureToggleService {

    boolean isEnabled(Feature feature);
}
