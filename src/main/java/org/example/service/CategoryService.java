package org.example.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.example.model.Category;
import org.example.model.UserSession;
import org.example.model.exception.NotFoundException;

/** Keeps the product categories and decides which ones customers may see. */
public class CategoryService {

    private final AuthService authService;
    private final Map<String, Category> categoriesById = new LinkedHashMap<>();

    public CategoryService(AuthService authService) {
        this.authService = authService;
    }

    public Category createCategory(UserSession session, String name) {
        authService.requireManager(session);
        Category category = new Category(name);
        categoriesById.put(category.getId(), category);
        return category;
    }

    public void deactivateCategory(UserSession session, String categoryId) {
        authService.requireManager(session);
        getById(categoryId).deactivate();
    }

    /** Only active categories that have a name are shown. */
    public List<Category> listActiveCategories() {
        return categoriesById.values().stream().filter(Category::isDisplayable).toList();
    }

    /** Every category, including inactive ones, for the manager's panel. */
    public List<Category> listAllCategories(UserSession session) {
        authService.requireManager(session);
        return new ArrayList<>(categoriesById.values());
    }

    public Category getById(String categoryId) {
        Category category = categoriesById.get(categoryId);
        if (category == null) {
            throw new NotFoundException("دسته‌بندی مورد نظر وجود ندارد.");
        }
        return category;
    }
}
