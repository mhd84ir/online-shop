package org.example.model;

import java.util.Comparator;
import java.util.List;

/** The orderings the shop offers out of the box. */
public enum StandardProductOrdering implements ProductOrdering {
    CHEAPEST("cheapest", Comparator.comparing(Product::getPrice)),
    MOST_EXPENSIVE("most-expensive", Comparator.comparing(Product::getPrice).reversed()),
    NEWEST("newest", Comparator.comparing(Product::getCreatedAt).reversed()),
    MOST_POPULAR("most-popular", Comparator.comparingInt(Product::getSoldCount).reversed()),
    HIGHEST_RATED("highest-rated", Comparator.comparingDouble(Product::getAverageRating).reversed());

    private final String key;
    private final Comparator<Product> comparator;

    StandardProductOrdering(String key, Comparator<Product> comparator) {
        this.key = key;
        this.comparator = comparator;
    }

    public static List<ProductOrdering> all() {
        return List.of(values());
    }

    @Override
    public String key() {
        return key;
    }

    @Override
    public Comparator<Product> comparator() {
        return comparator;
    }
}
