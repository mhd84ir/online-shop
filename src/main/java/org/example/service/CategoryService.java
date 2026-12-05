package org.example.service;

import java.util.List;
import org.example.model.Category;
import org.example.model.UserSession;
import org.example.model.exception.NotFoundException;
import org.example.repository.CategoryRepository;

/** Keeps the product categories and decides which ones customers may see. */
public class CategoryService {

    private final AuthService authService;
    private final CategoryRepository categories;

    public CategoryService(AuthService authService, CategoryRepository categories) {
        this.authService = authService;
        this.categories = categories;
    }

    public Category createCategory(UserSession session, String name) {
        authService.requireManager(session);
        Category category = new Category(name);
        categories.save(category);
        return category;
    }

    public void deactivateCategory(UserSession session, String categoryId) {
        authService.requireManager(session);
        Category category = getById(categoryId);
        category.deactivate();
        categories.save(category);
    }

    /** Only active categories that have a name are shown. */
    public List<Category> listActiveCategories() {
        return categories.findAll().stream().filter(Category::isDisplayable).toList();
    }

    /** Every category, including inactive ones, for the manager's panel. */
    public List<Category> listAllCategories(UserSession session) {
        authService.requireManager(session);
        return categories.findAll();
    }

    public Category getById(String categoryId) {
        return categories.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("دسته‌بندی مورد نظر وجود ندارد."));
    }
}
