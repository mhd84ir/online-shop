package org.example.model.filter;

import org.example.model.Product;

/** Only products of one category. */
public record CategoryCriterion(String categoryId) implements ProductCriterion {

    @Override
    public boolean matches(Product product) {
        return product.getCategory().getId().equals(categoryId);
    }

    @Override
    public void requireValidReferences(CategoryExistence categories) {
        categories.requireExists(categoryId);
    }
}
