package org.example.service;

import org.example.model.CardInfo;
import org.example.model.Money;

/** The external bank payment system. The shop only knows this interface. */
public interface PaymentGateway {

    /** Opens a bank transaction for the amount and returns its identifier. */
    String createTransaction(String orderId, Money amount);

    /** The customer types the card data on the gateway page; the gateway performs the transaction and reports the result. */
    void submitCard(String transactionId, CardInfo card);

    /** Sets who receives the results the gateway reports. */
    void setResultListener(PaymentResultListener listener);
}
