package org.example.service;

import org.example.model.Category;

/** Finding a category by its id. */
public interface CategoryLookup {

    /** The category; a missing one is a {@link org.example.model.exception.NotFoundException}. */
    Category getById(String categoryId);
}
