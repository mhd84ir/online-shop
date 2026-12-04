package org.example.model.filter;

import org.example.model.Product;

/** Only products that are active and in stock. */
public record AvailableOnlyCriterion() implements ProductCriterion {

    @Override
    public boolean matches(Product product) {
        return product.isAvailable();
    }
}
