package com.cosmocats.marketplace.application.category;

import com.cosmocats.marketplace.domain.exception.CategoryNotFoundException;
import com.cosmocats.marketplace.domain.model.Category;
import com.cosmocats.marketplace.domain.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categories;

    public CategoryServiceImpl(CategoryRepository categories) {
        this.categories = categories;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return categories.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Category findById(UUID id) {
        return categories.findById(id).orElseThrow(() -> new CategoryNotFoundException(id));
    }

    @Override
    public Category create(String name) {
        return categories.save(new Category(UUID.randomUUID(), name.strip()));
    }

    @Override
    public Category rename(UUID id, String newName) {
        Category existing = findById(id);
        return categories.save(new Category(existing.id(), newName.strip()));
    }

    @Override
    public void delete(UUID id) {
        if (!categories.deleteById(id)) {
            throw new CategoryNotFoundException(id);
        }
    }
}
