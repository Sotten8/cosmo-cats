package com.cosmocats.marketplace.web.security;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ApiKeyPropertiesTest {

    private static final String HASH = "17b44f51f177ea093a876f9aa73501ef7f81fb391923e4641afd978e9d79ae49";

    @Test
    void keepsValidHashes() {
        assertThat(new ApiKeyProperties(List.of(HASH)).sha256Hashes()).containsExactly(HASH);
    }

    @Test
    void missingHashesMeanNoKeys() {
        assertThat(new ApiKeyProperties(null).sha256Hashes()).isEmpty();
    }

    @Test
    void rejectsPlainKeyInsteadOfHash() {
        assertThatThrownBy(() -> new ApiKeyProperties(List.of("test-report-key")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("64 hex characters")
                .hasMessageNotContaining("test-report-key");
    }
}
