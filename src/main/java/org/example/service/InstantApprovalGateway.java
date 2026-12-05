package org.example.service;

import org.example.model.CardInfo;
import org.example.model.GatewayResult;
import org.example.model.Money;

/** A gateway whose bank approves every card for exactly the requested amount, for demos and sandbox runs. */
public class InstantApprovalGateway extends AbstractPaymentGateway {

    @Override
    protected GatewayResult decide(String transactionId, Money amount, CardInfo card) {
        return GatewayResult.approved(transactionId, amount);
    }
}
