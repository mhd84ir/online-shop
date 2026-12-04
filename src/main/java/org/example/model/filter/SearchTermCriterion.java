package org.example.model.filter;

import java.util.Locale;
import org.example.model.Product;

/** Products whose name, description, brand or category name contains the term, ignoring case. */
public record SearchTermCriterion(String term) implements ProductCriterion {

    @Override
    public boolean matches(Product product) {
        String needle = term.trim().toLowerCase(Locale.ROOT);
        return contains(product.getName(), needle) || contains(product.getDescription(), needle)
                || contains(product.getBrand(), needle) || contains(product.getCategory().getName(), needle);
    }

    private static boolean contains(String text, String needle) {
        return text != null && text.toLowerCase(Locale.ROOT).contains(needle);
    }
}
