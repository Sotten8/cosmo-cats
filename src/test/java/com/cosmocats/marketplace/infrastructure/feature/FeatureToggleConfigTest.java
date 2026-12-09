package com.cosmocats.marketplace.infrastructure.feature;

import com.cosmocats.marketplace.application.feature.Feature;
import com.cosmocats.marketplace.application.feature.FeatureToggleService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.core.env.SystemEnvironmentPropertySource;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class FeatureToggleConfigTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(FeatureToggleConfig.class);

    @Test
    void readsFlagsFromApplicationProperties() {
        runner.withInitializer(new ConfigDataApplicationContextInitializer())
                .run(context -> {
                    FeatureToggleService service = context.getBean(FeatureToggleService.class);
                    assertThat(service.isEnabled(Feature.COSMO_CATS)).isTrue();
                    assertThat(service.isEnabled(Feature.KITTY_PRODUCTS)).isFalse();
                });
    }

    @Test
    void environmentVariableOverridesFlag() {
        runner.withPropertyValues("feature.cosmoCats.enabled=true", "feature.kittyProducts.enabled=false")
                .withInitializer(context -> context.getEnvironment().getPropertySources().addFirst(
                        new SystemEnvironmentPropertySource("test-environment", Map.of(
                                "FEATURE_COSMOCATS_ENABLED", "false",
                                "FEATURE_KITTYPRODUCTS_ENABLED", "true"))))
                .run(context -> {
                    FeatureToggleService service = context.getBean(FeatureToggleService.class);
                    assertThat(service.isEnabled(Feature.COSMO_CATS)).isFalse();
                    assertThat(service.isEnabled(Feature.KITTY_PRODUCTS)).isTrue();
                });
    }

    @Test
    void environmentVariableWithoutPropertyEnablesFlag() {
        runner.withInitializer(context -> context.getEnvironment().getPropertySources().addFirst(
                        new SystemEnvironmentPropertySource("test-environment", Map.of(
                                "FEATURE_COSMOCATS_ENABLED", "true"))))
                .run(context -> assertThat(context.getBean(FeatureToggleService.class)
                        .isEnabled(Feature.COSMO_CATS)).isTrue());
    }

    @Test
    void missingFlagsAreDisabled() {
        runner.run(context -> {
            FeatureToggleService service = context.getBean(FeatureToggleService.class);
            assertThat(service.isEnabled(Feature.COSMO_CATS)).isFalse();
            assertThat(service.isEnabled(Feature.KITTY_PRODUCTS)).isFalse();
        });
    }
}
