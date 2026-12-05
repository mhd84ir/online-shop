package org.example.service;

import org.example.model.CardInfo;

/** The part of a payment gateway where the customer's card data is handed to the bank. */
public interface CardSubmitter {

    /**
     * The customer types the card data on the gateway page; the gateway performs the bank transaction.
     *
     * <p>Contract for every implementation: the transaction must be open and a result listener must be
     * registered. Exactly one result for this transaction is then delivered to the listener and the
     * transaction is closed. An unknown or already closed transaction throws
     * {@link org.example.model.exception.BusinessRuleViolationException} and delivers nothing.
     */
    void submitCard(String transactionId, CardInfo card);
}
