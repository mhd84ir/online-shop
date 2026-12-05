package org.example.service;

import org.example.model.Money;

/** The part of a payment gateway that opens a bank transaction for an order. */
public interface TransactionOpener {

    /**
     * Opens a bank transaction.
     *
     * @param orderId the order that is being paid
     * @param amount  the amount the bank must charge
     * @return the identifier of the new open transaction; it is never reused
     */
    String createTransaction(String orderId, Money amount);
}
