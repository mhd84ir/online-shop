package org.example.service.payment;

import java.util.Optional;
import org.example.model.GatewayResult;
import org.example.model.Order;
import org.example.model.Payment;

/** Only the exact amount of the order pays it. */
public class AmountMatchesCheck implements PaymentCheck {

    @Override
    public Optional<String> failureReason(Payment payment, Order order, GatewayResult result) {
        return result.paidAmount().equals(order.getTotalAmount())
                ? Optional.empty()
                : Optional.of("مبلغ پرداخت‌شده با مبلغ سفارش یکسان نیست.");
    }
}
