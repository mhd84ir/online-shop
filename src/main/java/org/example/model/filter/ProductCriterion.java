package org.example.model.filter;

import org.example.model.Product;

/**
 * One condition a product has to satisfy to appear in a filtered list. A new way of filtering is a new class that
 * implements this interface; {@link org.example.model.ProductFilter} does not change.
 */
@FunctionalInterface
public interface ProductCriterion {

    boolean matches(Product product);

    /** Criteria that refer to other objects (such as a category) check that the reference is valid. */
    default void requireValidReferences(CategoryExistence categories) {
    }
}
