package org.example.service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.example.model.CardInfo;
import org.example.model.GatewayResult;
import org.example.model.Money;
import org.example.model.exception.BusinessRuleViolationException;

/**
 * An in-memory stand-in for the bank. Its answer depends on the last four digits of the card:
 * 0000 means insufficient balance, 9999 means the bank charged a different amount, anything else succeeds.
 */
public class SimulatedPaymentGateway implements PaymentGateway {

    private final Map<String, Money> openTransactions = new HashMap<>();
    private PaymentResultListener listener;

    @Override
    public String createTransaction(String orderId, Money amount) {
        String transactionId = "TX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        openTransactions.put(transactionId, amount);
        return transactionId;
    }

    @Override
    public void submitCard(String transactionId, CardInfo card) {
        if (listener == null) {
            throw new IllegalStateException("No result listener is registered with the gateway");
        }
        Money amount = openTransactions.remove(transactionId);
        if (amount == null) {
            throw new BusinessRuleViolationException("تراکنش درگاه نامعتبر است یا قبلاً انجام شده است.");
        }
        listener.onResult(decide(transactionId, amount, card));
    }

    @Override
    public void setResultListener(PaymentResultListener listener) {
        this.listener = listener;
    }

    private GatewayResult decide(String transactionId, Money amount, CardInfo card) {
        if (card.cardNumber().endsWith("0000")) {
            return GatewayResult.declined(transactionId, amount, "موجودی کارت کافی نیست.");
        }
        if (card.cardNumber().endsWith("9999")) {
            return GatewayResult.approved(transactionId, Money.of(Math.max(0, amount.amount() - 1)));
        }
        return GatewayResult.approved(transactionId, amount);
    }
}
