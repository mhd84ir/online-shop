package org.example.service.payment;

import java.util.Optional;
import org.example.model.GatewayResult;
import org.example.model.Order;
import org.example.model.Payment;

/**
 * One rule a gateway result must pass before it may pay an order. New rules are added as new classes and
 * registered with the handler; the handler itself does not change.
 */
@FunctionalInterface
public interface PaymentCheck {

    /**
     * @return empty when the result passes; otherwise the reason the payment has to be marked as failed.
     *         A result that must not be processed at all (a protocol violation) is reported by an exception.
     */
    Optional<String> failureReason(Payment payment, Order order, GatewayResult result);
}
