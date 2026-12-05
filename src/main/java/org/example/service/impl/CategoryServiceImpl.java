package org.example.service.impl;

import java.util.List;
import org.example.model.Category;
import org.example.model.UserSession;
import org.example.model.exception.NotFoundException;
import org.example.repository.CategoryRepository;
import org.example.service.AccessGuard;
import org.example.service.CategoryService;

/** Keeps the product categories and decides which ones customers may see. */
public class CategoryServiceImpl implements CategoryService {

    private final AccessGuard accessGuard;
    private final CategoryRepository categories;

    public CategoryServiceImpl(AccessGuard accessGuard, CategoryRepository categories) {
        this.accessGuard = accessGuard;
        this.categories = categories;
    }

    @Override
    public Category createCategory(UserSession session, String name) {
        accessGuard.requireManager(session);
        Category category = new Category(name);
        categories.save(category);
        return category;
    }

    @Override
    public void deactivateCategory(UserSession session, String categoryId) {
        accessGuard.requireManager(session);
        Category category = getById(categoryId);
        category.deactivate();
        categories.save(category);
    }

    /** Only active categories that have a name are shown. */
    @Override
    public List<Category> listActiveCategories() {
        return categories.findAll().stream().filter(Category::isDisplayable).toList();
    }

    /** Every category, including inactive ones, for the manager's panel. */
    @Override
    public List<Category> listAllCategories(UserSession session) {
        accessGuard.requireManager(session);
        return categories.findAll();
    }

    @Override
    public Category getById(String categoryId) {
        return categories.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("دسته‌بندی مورد نظر وجود ندارد."));
    }
}
