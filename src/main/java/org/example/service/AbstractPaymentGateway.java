package org.example.service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.example.model.CardInfo;
import org.example.model.GatewayResult;
import org.example.model.Money;
import org.example.model.exception.BusinessRuleViolationException;

/**
 * Bookkeeping every gateway needs: open transactions, one-shot submission and result delivery. A concrete
 * gateway only decides what the bank answers, so no subclass can break the {@link CardSubmitter} contract.
 */
public abstract class AbstractPaymentGateway implements PaymentGateway {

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

    /** The bank's answer for one card and the amount that was requested. */
    protected abstract GatewayResult decide(String transactionId, Money amount, CardInfo card);
}
