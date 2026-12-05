package org.example.model.filter;

import org.example.model.Product;

/** Only products of one brand; the comparison ignores case. */
public record BrandCriterion(String brand) implements ProductCriterion {

    @Override
    public boolean matches(Product product) {
        return brand.trim().equalsIgnoreCase(product.getBrand());
    }
}
