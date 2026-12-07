package com.cosmocats.marketplace.application.category;

import com.cosmocats.marketplace.domain.model.Category;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.UUID;

public interface CategoryService {

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    List<Category> findAll();

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    Category findById(UUID id);

    @PreAuthorize("hasRole('ADMIN')")
    Category create(String name);

    @PreAuthorize("hasRole('ADMIN')")
    Category rename(UUID id, String newName);

    @PreAuthorize("hasRole('ADMIN')")
    void delete(UUID id);
}
