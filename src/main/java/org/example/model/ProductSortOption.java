package org.example.model;

import java.util.Comparator;

/** The only orderings a customer may choose for a product list. */
public enum ProductSortOption {
    CHEAPEST(Comparator.comparing(Product::getPrice)),
    MOST_EXPENSIVE(Comparator.comparing(Product::getPrice).reversed()),
    NEWEST(Comparator.comparing(Product::getCreatedAt).reversed()),
    MOST_POPULAR(Comparator.comparingInt(Product::getSoldCount).reversed()),
    HIGHEST_RATED(Comparator.comparingDouble(Product::getAverageRating).reversed());

    private final Comparator<Product> comparator;

    ProductSortOption(Comparator<Product> comparator) {
        this.comparator = comparator;
    }

    public Comparator<Product> comparator() {
        return comparator;
    }
}
