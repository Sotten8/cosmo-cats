package com.cosmocats.marketplace.application.feature;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FeatureTest {

    @Test
    void keyIsLowerCamelCaseOfConstantName() {
        assertThat(Feature.COSMO_CATS.key()).isEqualTo("cosmoCats");
        assertThat(Feature.KITTY_PRODUCTS.key()).isEqualTo("kittyProducts");
    }
}
