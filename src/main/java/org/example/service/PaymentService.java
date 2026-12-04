package org.example.service;

import org.example.model.CardInfo;
import org.example.model.Payment;
import org.example.model.UserSession;

/** Starts the payment of an order and lets the customer pay it through the gateway. */
public interface PaymentService {

    /** Opens a gateway transaction for the order's system-calculated total; an open attempt is reused. */
    Payment initiatePayment(UserSession session, String orderId);

    /**
     * The customer enters the card on the gateway page. The gateway reports its result to the
     * {@link PaymentResultHandler}, so the returned attempt already has its final status.
     */
    Payment payWithCard(UserSession session, String orderId, CardInfo card);
}
