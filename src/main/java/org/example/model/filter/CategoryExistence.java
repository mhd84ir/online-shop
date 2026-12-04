package org.example.model.filter;

/** Lets a criterion check that the category it names exists; the check throws when it does not. */
@FunctionalInterface
public interface CategoryExistence {

    void requireExists(String categoryId);
}
