package org.example.repository.memory;

import org.example.model.Category;
import org.example.repository.CategoryRepository;

/** In-memory storage of the categories. */
public class InMemoryCategoryRepository extends InMemoryRepository<Category> implements CategoryRepository {

    public InMemoryCategoryRepository() {
        super(Category::getId);
    }
}
