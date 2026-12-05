package org.example.model.filter;

import org.example.model.Product;
import org.example.model.Rating;

/** Products whose average rating reaches a minimum. */
public record MinimumRatingCriterion(Rating minimum) implements ProductCriterion {

    @Override
    public boolean matches(Product product) {
        return product.getAverageRating() >= minimum.value();
    }
}
