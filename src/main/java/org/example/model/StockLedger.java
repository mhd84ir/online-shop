package org.example.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.example.model.exception.BusinessRuleViolationException;
import org.example.model.exception.ValidationException;

/**
 * The quantity of one product that is in stock and the history of every change to it. The stock can never go
 * below zero and no change happens without being recorded.
 */
public final class StockLedger {

    private final String productId;
    private int quantity;
    private final List<StockChange> history = new ArrayList<>();

    public StockLedger(String productId, int initialQuantity) {
        requireNonNegative(initialQuantity);
        this.productId = productId;
        this.quantity = initialQuantity;
    }

    public static void requireNonNegative(int quantity) {
        if (quantity < 0) {
            throw new ValidationException("موجودی نباید منفی باشد.");
        }
    }

    public int quantity() {
        return quantity;
    }

    public boolean isEmpty() {
        return quantity == 0;
    }

    /** True when the requested amount is at least one and the stock can serve it. */
    public boolean covers(int amount) {
        return amount >= 1 && quantity >= amount;
    }

    public void increase(int amount, String changedByUserId) {
        requirePositive(amount);
        change(amount, StockChangeReason.MANUAL_INCREASE, changedByUserId);
    }

    public void decrease(int amount, String changedByUserId) {
        requirePositive(amount);
        change(-amount, StockChangeReason.MANUAL_DECREASE, changedByUserId);
    }

    /** Takes sold units out of stock after an order was paid. */
    public void sell(int amount, String buyerUserId) {
        requirePositive(amount);
        change(-amount, StockChangeReason.ORDER_PAID, buyerUserId);
    }

    /** Sets the stock to a new quantity, recording the difference; nothing is recorded when it is unchanged. */
    public void adjustTo(int newQuantity, String changedByUserId) {
        requireNonNegative(newQuantity);
        if (newQuantity == quantity) {
            return;
        }
        StockChangeReason reason = newQuantity > quantity
                ? StockChangeReason.MANUAL_INCREASE : StockChangeReason.MANUAL_DECREASE;
        record(newQuantity, reason, changedByUserId);
    }

    public List<StockChange> history() {
        return Collections.unmodifiableList(history);
    }

    private void change(int delta, StockChangeReason reason, String changedByUserId) {
        int newQuantity = quantity + delta;
        if (newQuantity < 0) {
            throw new BusinessRuleViolationException("موجودی نمی‌تواند کمتر از صفر شود.");
        }
        record(newQuantity, reason, changedByUserId);
    }

    private void record(int newQuantity, StockChangeReason reason, String changedByUserId) {
        history.add(new StockChange(productId, quantity, newQuantity, reason, changedByUserId));
        quantity = newQuantity;
    }

    private static void requirePositive(int amount) {
        if (amount <= 0) {
            throw new ValidationException("مقدار تغییر باید بیشتر از صفر باشد.");
        }
    }
}
