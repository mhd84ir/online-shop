package org.example.model;

import org.example.model.exception.ValidationException;

/** The criteria a customer can combine to narrow a product list. A null criterion means "any". */
public record ProductFilter(
        String categoryId,
        Money minPrice,
        Money maxPrice,
        String brand,
        Rating minRating,
        boolean onlyAvailable) {

    public ProductFilter {
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new ValidationException("حداقل قیمت نباید از حداکثر قیمت بیشتر باشد.");
        }
    }

    public static ProductFilter none() {
        return new ProductFilter(null, null, null, null, null, false);
    }

    public ProductFilter inCategory(String newCategoryId) {
        return new ProductFilter(newCategoryId, minPrice, maxPrice, brand, minRating, onlyAvailable);
    }

    public ProductFilter withPriceRange(Money newMin, Money newMax) {
        return new ProductFilter(categoryId, newMin, newMax, brand, minRating, onlyAvailable);
    }

    public ProductFilter withBrand(String newBrand) {
        return new ProductFilter(categoryId, minPrice, maxPrice, newBrand, minRating, onlyAvailable);
    }

    public ProductFilter withMinRating(Rating newMinRating) {
        return new ProductFilter(categoryId, minPrice, maxPrice, brand, newMinRating, onlyAvailable);
    }

    public ProductFilter availableOnly() {
        return new ProductFilter(categoryId, minPrice, maxPrice, brand, minRating, true);
    }

    public boolean matches(Product product) {
        return (categoryId == null || product.getCategory().getId().equals(categoryId))
                && (minPrice == null || product.getPrice().compareTo(minPrice) >= 0)
                && (maxPrice == null || product.getPrice().compareTo(maxPrice) <= 0)
                && (brand == null || brand.isBlank() || brand.trim().equalsIgnoreCase(product.getBrand()))
                && (minRating == null || product.getAverageRating() >= minRating.value())
                && (!onlyAvailable || product.isAvailable());
    }
}
