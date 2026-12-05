package org.example.service;

import org.example.model.CardInfo;
import org.example.model.GatewayResult;
import org.example.model.Money;

/**
 * An in-memory stand-in for the bank. Its answer depends on the last four digits of the card:
 * 0000 means insufficient balance, 9999 means the bank charged a different amount, anything else succeeds.
 */
public class SimulatedPaymentGateway extends AbstractPaymentGateway {

    @Override
    protected GatewayResult decide(String transactionId, Money amount, CardInfo card) {
        if (card.cardNumber().endsWith("0000")) {
            return GatewayResult.declined(transactionId, amount, "موجودی کارت کافی نیست.");
        }
        if (card.cardNumber().endsWith("9999")) {
            return GatewayResult.approved(transactionId, Money.of(Math.max(0, amount.amount() - 1)));
        }
        return GatewayResult.approved(transactionId, amount);
    }
}
