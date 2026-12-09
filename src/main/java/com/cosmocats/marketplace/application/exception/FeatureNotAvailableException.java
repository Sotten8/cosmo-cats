package com.cosmocats.marketplace.application.exception;

import com.cosmocats.marketplace.application.feature.Feature;

public class FeatureNotAvailableException extends RuntimeException {

    public FeatureNotAvailableException(Feature feature) {
        super("Feature '" + feature.key() + "' is not available");
    }
}
