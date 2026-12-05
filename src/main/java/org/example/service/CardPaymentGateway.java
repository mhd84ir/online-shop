package org.example.service;

/** What the shop needs to take a card payment: open a transaction and submit the card. */
public interface CardPaymentGateway extends TransactionOpener, CardSubmitter {
}
