package org.example.service;

/** Answers whether a customer has bought a product. */
public interface PurchaseHistory {

    /** True when the customer has a paid order that contains the product. */
    boolean hasPurchased(String customerId, String productId);
}
