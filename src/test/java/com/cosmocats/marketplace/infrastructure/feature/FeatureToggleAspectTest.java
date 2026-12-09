package com.cosmocats.marketplace.infrastructure.feature;

import com.cosmocats.marketplace.application.exception.FeatureNotAvailableException;
import com.cosmocats.marketplace.application.feature.Feature;
import com.cosmocats.marketplace.application.feature.FeatureToggle;
import com.cosmocats.marketplace.application.feature.FeatureToggleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FeatureToggleAspectTest {

    @Mock
    private FeatureToggleService featureToggleService;

    private KittyShop target;
    private KittyShop proxy;

    @BeforeEach
    void setUp() {
        target = new KittyShop();
        AspectJProxyFactory factory = new AspectJProxyFactory(target);
        factory.addAspect(new FeatureToggleAspect(featureToggleService));
        proxy = factory.getProxy();
    }

    @Test
    void enabledFeatureRunsMethod() {
        when(featureToggleService.isEnabled(Feature.KITTY_PRODUCTS)).thenReturn(true);

        assertThat(proxy.kittyProducts()).isEqualTo("Kitty Yarn");
        assertThat(target.calls).isEqualTo(1);
    }

    @Test
    void disabledFeatureThrowsWithoutRunningMethod() {
        when(featureToggleService.isEnabled(Feature.KITTY_PRODUCTS)).thenReturn(false);

        assertThatThrownBy(() -> proxy.kittyProducts())
                .isInstanceOf(FeatureNotAvailableException.class)
                .hasMessage("Feature 'kittyProducts' is not available");
        assertThat(target.calls).isZero();
    }

    @Test
    void methodWithoutToggleIsNotChecked() {
        assertThat(proxy.untoggled()).isEqualTo("Plain Yarn");
        verifyNoInteractions(featureToggleService);
    }

    static class KittyShop {

        int calls;

        @FeatureToggle(Feature.KITTY_PRODUCTS)
        public String kittyProducts() {
            calls++;
            return "Kitty Yarn";
        }

        public String untoggled() {
            return "Plain Yarn";
        }
    }
}
