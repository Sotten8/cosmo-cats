package com.cosmocats.marketplace.application.cosmocat;

import com.cosmocats.marketplace.application.exception.FeatureNotAvailableException;
import com.cosmocats.marketplace.application.feature.Feature;
import com.cosmocats.marketplace.application.feature.FeatureToggleService;
import com.cosmocats.marketplace.domain.model.CosmoCat;
import com.cosmocats.marketplace.domain.repository.CosmoCatRepository;
import com.cosmocats.marketplace.infrastructure.feature.FeatureToggleAspect;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CosmoCatServiceImplTest {

    private static final CosmoCat NEBULA =
            new CosmoCat(UUID.fromString("c0000000-0000-0000-0000-000000000001"), "Nebula", "Mars");

    @Mock
    private CosmoCatRepository cosmoCats;
    @Mock
    private FeatureToggleService featureToggleService;

    private CosmoCatService service;

    @BeforeEach
    void setUp() {
        AspectJProxyFactory factory = new AspectJProxyFactory(new CosmoCatServiceImpl(cosmoCats));
        factory.addAspect(new FeatureToggleAspect(featureToggleService));
        service = factory.getProxy();
    }

    @Test
    void getCosmoCatsReturnsCatsWhenFeatureIsEnabled() {
        when(featureToggleService.isEnabled(Feature.COSMO_CATS)).thenReturn(true);
        when(cosmoCats.findAll()).thenReturn(List.of(NEBULA));

        assertThat(service.getCosmoCats()).containsExactly(NEBULA);
    }

    @Test
    void getCosmoCatsThrowsWhenFeatureIsDisabled() {
        when(featureToggleService.isEnabled(Feature.COSMO_CATS)).thenReturn(false);

        assertThatThrownBy(() -> service.getCosmoCats())
                .isInstanceOf(FeatureNotAvailableException.class)
                .hasMessage("Feature 'cosmoCats' is not available");
        verifyNoInteractions(cosmoCats);
    }
}
