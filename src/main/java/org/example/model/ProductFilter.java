package org.example.model;

import java.util.ArrayList;
import java.util.List;
import org.example.model.filter.AvailableOnlyCriterion;
import org.example.model.filter.BrandCriterion;
import org.example.model.filter.CategoryCriterion;
import org.example.model.filter.CategoryExistence;
import org.example.model.filter.MinimumRatingCriterion;
import org.example.model.filter.PriceRangeCriterion;
import org.example.model.filter.ProductCriterion;

/**
 * The conditions a customer combines to narrow a product list. It only keeps a list of criteria and asks each of
 * them, so a new kind of condition is added as a new {@link ProductCriterion} without editing this class.
 * Instances are immutable; every change returns a new filter.
 */
public final class ProductFilter {

    private final List<ProductCriterion> criteria;

    private ProductFilter(List<ProductCriterion> criteria) {
        this.criteria = List.copyOf(criteria);
    }

    public static ProductFilter none() {
        return new ProductFilter(List.of());
    }

    /** Adds one more condition; a product has to satisfy all of them. */
    public ProductFilter with(ProductCriterion criterion) {
        List<ProductCriterion> extended = new ArrayList<>(criteria);
        extended.add(criterion);
        return new ProductFilter(extended);
    }

    /** A null id removes the category condition. */
    public ProductFilter inCategory(String categoryId) {
        return replacing(CategoryCriterion.class, categoryId == null ? null : new CategoryCriterion(categoryId));
    }

    /** Either bound may be null; two null bounds remove the price condition. */
    public ProductFilter withPriceRange(Money minimum, Money maximum) {
        return replacing(PriceRangeCriterion.class,
                minimum == null && maximum == null ? null : new PriceRangeCriterion(minimum, maximum));
    }

    /** A blank brand removes the brand condition. */
    public ProductFilter withBrand(String brand) {
        return replacing(BrandCriterion.class, brand == null || brand.isBlank() ? null : new BrandCriterion(brand));
    }

    public ProductFilter withMinRating(Rating minimum) {
        return replacing(MinimumRatingCriterion.class, minimum == null ? null : new MinimumRatingCriterion(minimum));
    }

    public ProductFilter availableOnly() {
        return replacing(AvailableOnlyCriterion.class, new AvailableOnlyCriterion());
    }

    public boolean matches(Product product) {
        return criteria.stream().allMatch(criterion -> criterion.matches(product));
    }

    /** Lets every condition check the objects it refers to. */
    public void requireValidReferences(CategoryExistence categories) {
        criteria.forEach(criterion -> criterion.requireValidReferences(categories));
    }

    public List<ProductCriterion> criteria() {
        return criteria;
    }

    private ProductFilter replacing(Class<? extends ProductCriterion> type, ProductCriterion replacement) {
        List<ProductCriterion> updated = new ArrayList<>(criteria);
        updated.removeIf(type::isInstance);
        if (replacement != null) {
            updated.add(replacement);
        }
        return new ProductFilter(updated);
    }
}
