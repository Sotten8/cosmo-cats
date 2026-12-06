package com.cosmocats.marketplace.domain.exception;

import java.util.UUID;

public class CategoryNotFoundException extends RuntimeException {

    public CategoryNotFoundException(UUID categoryId) {
        super("Category with id '" + categoryId + "' does not exist.");
    }
}
