package org.example.model.filter;

import org.example.model.Money;
import org.example.model.Product;
import org.example.model.exception.ValidationException;

/** Products whose price lies between the two bounds; a null bound is open. */
public record PriceRangeCriterion(Money minimum, Money maximum) implements ProductCriterion {

    public PriceRangeCriterion {
        if (minimum != null && maximum != null && minimum.compareTo(maximum) > 0) {
            throw new ValidationException("حداقل قیمت نباید از حداکثر قیمت بیشتر باشد.");
        }
    }

    @Override
    public boolean matches(Product product) {
        return (minimum == null || product.getPrice().compareTo(minimum) >= 0)
                && (maximum == null || product.getPrice().compareTo(maximum) <= 0);
    }
}
