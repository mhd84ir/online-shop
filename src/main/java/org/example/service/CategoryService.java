package org.example.service;

import java.util.List;
import org.example.model.Category;
import org.example.model.UserSession;

/** Keeps the product categories and decides which ones customers may see. */
public interface CategoryService extends CategoryLookup {

    /** Manager only. */
    Category createCategory(UserSession session, String name);

    /** Manager only. */
    void deactivateCategory(UserSession session, String categoryId);

    /** Only active categories that have a name are shown. */
    List<Category> listActiveCategories();

    /** Every category, including inactive ones, for the manager's panel. */
    List<Category> listAllCategories(UserSession session);
}
