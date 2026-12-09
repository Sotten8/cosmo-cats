package com.cosmocats.marketplace.application.feature;

import java.util.Locale;

public enum Feature {

    COSMO_CATS,
    KITTY_PRODUCTS;

    public String key() {
        StringBuilder key = new StringBuilder();
        for (String word : name().toLowerCase(Locale.ROOT).split("_")) {
            key.append(key.isEmpty() ? word : Character.toUpperCase(word.charAt(0)) + word.substring(1));
        }
        return key.toString();
    }
}
