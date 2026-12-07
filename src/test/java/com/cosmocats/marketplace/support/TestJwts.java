package com.cosmocats.marketplace.support;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;

public final class TestJwts {

    public static final String ISSUER = "http://localhost:8089";
    public static final String AUDIENCE = "cosmo-cats-marketplace";
    public static final String JWKS_PATH = "/.well-known/jwks.json";
    public static final Duration LIFETIME = Duration.ofHours(1);

    private TestJwts() {
    }

    public static RSAKey newKey(String keyId) {
        try {
            return new RSAKeyGenerator(2048).keyID(keyId).generate();
        } catch (JOSEException ex) {
            throw new IllegalStateException("Could not generate an RSA key", ex);
        }
    }

    public static JWTClaimsSet.Builder claims(Instant issuedAt, String... roles) {
        return new JWTClaimsSet.Builder()
                .issuer(ISSUER)
                .audience(AUDIENCE)
                .subject("cosmo-cat")
                .issueTime(Date.from(issuedAt))
                .expirationTime(Date.from(issuedAt.plus(LIFETIME)))
                .claim("roles", List.of(roles));
    }

    public static String sign(RSAKey key, JWTClaimsSet claims) {
        SignedJWT jwt = new SignedJWT(new JWSHeader.Builder(JWSAlgorithm.RS256)
                .keyID(key.getKeyID())
                .type(JOSEObjectType.JWT)
                .build(), claims);
        try {
            jwt.sign(new RSASSASigner(key));
        } catch (JOSEException ex) {
            throw new IllegalStateException("Could not sign a JWT", ex);
        }
        return jwt.serialize();
    }

    public static String jwks(RSAKey key) {
        return new JWKSet(key.toPublicJWK()).toString();
    }
}
