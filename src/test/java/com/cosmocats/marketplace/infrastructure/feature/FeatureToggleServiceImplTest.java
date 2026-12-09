package com.cosmocats.marketplace.infrastructure.feature;

import com.cosmocats.marketplace.application.feature.Feature;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class FeatureToggleServiceImplTest {

    @Test
    void enabledFlagIsEnabled() {
        FeatureToggleServiceImpl service = new FeatureToggleServiceImpl(Map.of("cosmoCats", new FeatureFlag(true)));

        assertThat(service.isEnabled(Feature.COSMO_CATS)).isTrue();
    }

    @Test
    void disabledFlagIsDisabled() {
        FeatureToggleServiceImpl service = new FeatureToggleServiceImpl(Map.of("kittyProducts", new FeatureFlag(false)));

        assertThat(service.isEnabled(Feature.KITTY_PRODUCTS)).isFalse();
    }

    @Test
    void featureWithoutFlagIsDisabled() {
        FeatureToggleServiceImpl service = new FeatureToggleServiceImpl(Map.of());

        assertThat(service.isEnabled(Feature.COSMO_CATS)).isFalse();
    }
}
