package com.cosmocats.marketplace.web.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.regex.Pattern;

@ConfigurationProperties(prefix = "cosmo.security.api-key")
public record ApiKeyProperties(List<String> sha256Hashes) {

    private static final Pattern SHA256_HEX = Pattern.compile("[0-9a-fA-F]{64}");

    public ApiKeyProperties {
        sha256Hashes = sha256Hashes == null ? List.of() : List.copyOf(sha256Hashes);
        for (String hash : sha256Hashes) {
            if (!SHA256_HEX.matcher(hash).matches()) {
                throw new IllegalArgumentException(
                        "cosmo.security.api-key.sha256-hashes must hold SHA-256 hashes as 64 hex characters");
            }
        }
    }
}
