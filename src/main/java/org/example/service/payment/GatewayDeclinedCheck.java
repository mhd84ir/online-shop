package org.example.service.payment;

import java.util.Optional;
import org.example.model.GatewayResult;
import org.example.model.Order;
import org.example.model.Payment;

/** A result the bank declined fails the payment with the bank's reason. */
public class GatewayDeclinedCheck implements PaymentCheck {

    @Override
    public Optional<String> failureReason(Payment payment, Order order, GatewayResult result) {
        return result.approved() ? Optional.empty() : Optional.of(result.failureReason());
    }
}
