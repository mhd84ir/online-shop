package org.example.service;

import java.util.List;
import java.util.Optional;
import org.example.model.GatewayResult;
import org.example.model.Order;
import org.example.model.Payment;
import org.example.model.exception.BusinessRuleViolationException;
import org.example.model.exception.NotFoundException;
import org.example.repository.OrderRepository;
import org.example.repository.PaymentRepository;
import org.example.service.payment.AmountMatchesCheck;
import org.example.service.payment.DuplicateResultCheck;
import org.example.service.payment.GatewayDeclinedCheck;
import org.example.service.payment.PaymentCheck;

/**
 * Verifies the results the gateway reports and applies them. A result must pass every {@link PaymentCheck}; a
 * failed check fails the payment and leaves the order payable. A good result registers the payment once, takes the
 * stock out and marks the order paid.
 */
public class PaymentResultHandler implements PaymentResultListener {

    private final PaymentRepository payments;
    private final OrderRepository orders;
    private final InventoryService inventoryService;
    private final List<PaymentCheck> checks;

    public PaymentResultHandler(PaymentRepository payments, OrderRepository orders,
                                InventoryService inventoryService, List<PaymentCheck> checks) {
        this.payments = payments;
        this.orders = orders;
        this.inventoryService = inventoryService;
        this.checks = List.copyOf(checks);
    }

    /** The rules of the shop: declined results fail, repeated approvals are refused, the amount must match. */
    public static List<PaymentCheck> standardChecks() {
        return List.of(new GatewayDeclinedCheck(), new DuplicateResultCheck(), new AmountMatchesCheck());
    }

    @Override
    public void onResult(GatewayResult result) {
        Payment payment = payments.findByTransactionId(result.transactionId()).orElseThrow(() ->
                new BusinessRuleViolationException("این نتیجه از طرف درگاه پرداخت و برای تراکنش شناخته‌شده‌ای نیست."));
        Order order = orders.findById(payment.getOrderId())
                .orElseThrow(() -> new NotFoundException("سفارش مربوط به این پرداخت وجود ندارد."));
        for (PaymentCheck check : checks) {
            Optional<String> reason = check.failureReason(payment, order, result);
            if (reason.isPresent()) {
                fail(payment, reason.get());
                return;
            }
        }
        try {
            inventoryService.deductStockForPaidOrder(order);
        } catch (BusinessRuleViolationException e) {
            fail(payment, e.getMessage());
            return;
        }
        payment.markSuccessful();
        order.markAsPaid();
        payments.save(payment);
        orders.save(order);
    }

    private void fail(Payment payment, String reason) {
        payment.markFailed(reason);
        payments.save(payment);
    }
}
