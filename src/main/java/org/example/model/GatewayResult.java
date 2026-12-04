package org.example.model;

/** The result of a bank transaction as reported by the payment gateway to the shop. */
public record GatewayResult(String transactionId, boolean approved, Money paidAmount, String failureReason) {

    public static GatewayResult approved(String transactionId, Money paidAmount) {
        return new GatewayResult(transactionId, true, paidAmount, null);
    }

    public static GatewayResult declined(String transactionId, Money attemptedAmount, String reason) {
        return new GatewayResult(transactionId, false, attemptedAmount, reason);
    }
}
