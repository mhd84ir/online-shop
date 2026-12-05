package org.example.service.payment;

import java.util.Optional;
import org.example.model.GatewayResult;
import org.example.model.Order;
import org.example.model.Payment;
import org.example.model.exception.BusinessRuleViolationException;

/** A successful payment is registered once: a second approval for it is refused. */
public class DuplicateResultCheck implements PaymentCheck {

    @Override
    public Optional<String> failureReason(Payment payment, Order order, GatewayResult result) {
        if (payment.isSuccessful()) {
            throw new BusinessRuleViolationException("این پرداخت قبلاً با موفقیت ثبت شده است.");
        }
        return Optional.empty();
    }
}
