package com.cosmocats.marketplace.application.category;

import com.cosmocats.marketplace.domain.model.Category;

import java.util.List;
import java.util.UUID;

public interface CategoryService {

    List<Category> findAll();

    Category findById(UUID id);

    Category create(String name);

    Category rename(UUID id, String newName);

    void delete(UUID id);
}
