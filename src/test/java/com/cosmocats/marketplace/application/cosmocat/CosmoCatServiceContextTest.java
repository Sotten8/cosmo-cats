package com.cosmocats.marketplace.application.cosmocat;

import com.cosmocats.marketplace.application.exception.FeatureNotAvailableException;
import com.cosmocats.marketplace.domain.model.CosmoCat;
import com.cosmocats.marketplace.domain.repository.CosmoCatRepository;
import com.cosmocats.marketplace.infrastructure.feature.FeatureToggleAspect;
import com.cosmocats.marketplace.infrastructure.feature.FeatureToggleConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.aop.AopAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CosmoCatServiceContextTest {

    private static final CosmoCat NEBULA =
            new CosmoCat(UUID.fromString("c0000000-0000-0000-0000-000000000001"), "Nebula", "Mars");

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(AopAutoConfiguration.class))
            .withUserConfiguration(MethodSecurity.class, FeatureToggleConfig.class,
                    FeatureToggleAspect.class, CosmoCatServiceImpl.class)
            .withBean(CosmoCatRepository.class, () -> () -> List.of(NEBULA));

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void enabledFlagInPropertiesAllowsGetCosmoCats() {
        authenticateAs("ROLE_USER");

        runner.withPropertyValues("feature.cosmoCats.enabled=true")
                .run(context -> assertThat(context.getBean(CosmoCatService.class).getCosmoCats())
                        .containsExactly(NEBULA));
    }

    @Test
    void disabledFlagInPropertiesBlocksGetCosmoCats() {
        authenticateAs("ROLE_USER");

        runner.withPropertyValues("feature.cosmoCats.enabled=false")
                .run(context -> assertThatThrownBy(() -> context.getBean(CosmoCatService.class).getCosmoCats())
                        .isInstanceOf(FeatureNotAvailableException.class));
    }

    @Test
    void roleIsCheckedBeforeFeatureFlag() {
        authenticateAs("ROLE_SERVICE");

        runner.withPropertyValues("feature.cosmoCats.enabled=false")
                .run(context -> assertThatThrownBy(() -> context.getBean(CosmoCatService.class).getCosmoCats())
                        .isInstanceOf(AuthorizationDeniedException.class));
    }

    private static void authenticateAs(String authority) {
        SecurityContextHolder.getContext().setAuthentication(
                new TestingAuthenticationToken("cat", "n/a", authority));
    }

    @Configuration
    @EnableMethodSecurity
    static class MethodSecurity {
    }
}
