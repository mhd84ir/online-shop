package org.example.model;

import org.example.model.exception.ValidationException;

/** One purchased line of an order: the product name and price are frozen at order time. */
public record OrderItem(String productId, String productName, Money unitPrice, int quantity) {

    public OrderItem {
        if (quantity < 1) {
            throw new ValidationException("تعداد هر قلم سفارش باید حداقل ۱ باشد.");
        }
    }

    public Money lineTotal() {
        return unitPrice.times(quantity);
    }
}
