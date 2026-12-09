package com.cosmocats.marketplace.infrastructure.feature;

import com.cosmocats.marketplace.application.feature.Feature;
import com.cosmocats.marketplace.application.feature.FeatureToggleService;

import java.util.Map;

public class FeatureToggleServiceImpl implements FeatureToggleService {

    private final Map<String, FeatureFlag> flags;

    public FeatureToggleServiceImpl(Map<String, FeatureFlag> flags) {
        this.flags = Map.copyOf(flags);
    }

    @Override
    public boolean isEnabled(Feature feature) {
        FeatureFlag flag = flags.get(feature.key());
        return flag != null && flag.enabled();
    }
}
