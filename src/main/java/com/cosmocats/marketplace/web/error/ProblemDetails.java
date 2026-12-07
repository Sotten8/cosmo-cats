package com.cosmocats.marketplace.web.error;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.net.URI;

public final class ProblemDetails {

    public static final String ERROR_BASE = "https://cosmo-cats.market/errors/";

    private ProblemDetails() {
    }

    public static ProblemDetail create(HttpStatus status, String typeSlug, String title,
                                       String detail, String instance) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setType(URI.create(ERROR_BASE + typeSlug));
        pd.setTitle(title);
        pd.setInstance(URI.create(instance));
        return pd;
    }

    public static ProblemDetail unauthorized(String detail, String instance) {
        return create(HttpStatus.UNAUTHORIZED, "unauthorized", "Unauthorized", detail, instance);
    }

    public static ProblemDetail authenticationUnavailable(String instance) {
        return create(HttpStatus.SERVICE_UNAVAILABLE, "authentication-unavailable", "Service Unavailable",
                "The credentials cannot be checked right now. Try again later.", instance);
    }

    public static ProblemDetail forbidden(String instance) {
        return create(HttpStatus.FORBIDDEN, "forbidden", "Forbidden",
                "You do not have permission to perform this action.", instance);
    }
}
