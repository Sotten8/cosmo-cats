package com.cosmocats.marketplace.support;

import com.nimbusds.jose.jwk.RSAKey;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

public final class LocalCredentials {

    private static final String KEY_ID = "local-key";

    private LocalCredentials() {
    }

    public static void main(String[] args) throws Exception {
        Path jwksFile = Path.of(args[0], "jwks.json");
        Path keyFile = Path.of(args[1], "signing-key.json");
        RSAKey key = loadOrCreateKey(keyFile);
        Files.createDirectories(jwksFile.getParent());
        Files.writeString(jwksFile, TestJwts.jwks(key));

        Instant now = Instant.now();
        String apiKey = newApiKey();
        System.out.println("JWKS for WireMock: " + jwksFile);
        System.out.println("Tokens are valid for " + TestJwts.LIFETIME.toMinutes() + " minutes.");
        System.out.println("USER token:  " + TestJwts.sign(key, TestJwts.claims(now, "USER").build()));
        System.out.println("ADMIN token: " + TestJwts.sign(key, TestJwts.claims(now, "ADMIN").build()));
        System.out.println("API key:     " + apiKey);
        System.out.println("COSMO_API_KEY_SHA256_HASHES=" + sha256Hex(apiKey));
    }

    private static RSAKey loadOrCreateKey(Path keyFile) throws Exception {
        if (Files.exists(keyFile)) {
            return RSAKey.parse(Files.readString(keyFile));
        }
        RSAKey key = TestJwts.newKey(KEY_ID);
        Files.createDirectories(keyFile.getParent());
        Files.writeString(keyFile, key.toJSONString());
        return key;
    }

    private static String newApiKey() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String sha256Hex(String value) throws Exception {
        byte[] hash = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(hash);
    }
}
