package org.example.model;

import java.time.LocalDateTime;

/** One entry of a product's stock history. */
public class StockChange {

    private final String id;
    private final String productId;
    private final int oldQuantity;
    private final int newQuantity;
    private final StockChangeReason reason;
    private final String changedByUserId;
    private final LocalDateTime changedAt;

    StockChange(String productId, int oldQuantity, int newQuantity, StockChangeReason reason, String changedByUserId) {
        this.id = IdGenerator.newId();
        this.productId = productId;
        this.oldQuantity = oldQuantity;
        this.newQuantity = newQuantity;
        this.reason = reason;
        this.changedByUserId = changedByUserId;
        this.changedAt = LocalDateTime.now();
    }

    public int getDelta() {
        return newQuantity - oldQuantity;
    }

    public String getId() {
        return id;
    }

    public String getProductId() {
        return productId;
    }

    public int getOldQuantity() {
        return oldQuantity;
    }

    public int getNewQuantity() {
        return newQuantity;
    }

    public StockChangeReason getReason() {
        return reason;
    }

    public String getChangedByUserId() {
        return changedByUserId;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }
}
