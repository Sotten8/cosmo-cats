package com.cosmocats.marketplace.infrastructure.feature;

import com.cosmocats.marketplace.application.feature.Feature;
import com.cosmocats.marketplace.application.feature.FeatureToggleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.bind.BindResult;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Configuration
public class FeatureToggleConfig {

    private static final Logger log = LoggerFactory.getLogger(FeatureToggleConfig.class);
    private static final String PREFIX = "feature.";

    @Bean
    public FeatureToggleService featureToggleService(Environment environment) {
        Binder binder = Binder.get(environment);
        Map<String, FeatureFlag> flags = new HashMap<>();
        for (Feature feature : Feature.values()) {
            BindResult<FeatureFlag> flag =
                    binder.bind(PREFIX + feature.key().toLowerCase(Locale.ROOT), FeatureFlag.class);
            if (flag.isBound()) {
                flags.put(feature.key(), flag.get());
                log.info("Feature '{}' is {}", feature.key(), flag.get().enabled() ? "enabled" : "disabled");
            } else {
                log.warn("Feature '{}' has no flag in the configuration, so it is disabled", feature.key());
            }
        }
        return new FeatureToggleServiceImpl(flags);
    }
}
