package org.example.service;

import org.example.model.GatewayResult;
import org.example.model.Order;
import org.example.model.Payment;
import org.example.model.exception.BusinessRuleViolationException;
import org.example.model.exception.NotFoundException;
import org.example.repository.OrderRepository;
import org.example.repository.PaymentRepository;

/**
 * Verifies the results the gateway reports and applies them: a failed or doubtful result fails the payment and
 * leaves the order payable; a good one registers the payment once, takes the stock out and marks the order paid.
 */
public class PaymentResultHandler implements PaymentResultListener {

    private final PaymentRepository payments;
    private final OrderRepository orders;
    private final InventoryService inventoryService;

    public PaymentResultHandler(PaymentRepository payments, OrderRepository orders, InventoryService inventoryService) {
        this.payments = payments;
        this.orders = orders;
        this.inventoryService = inventoryService;
    }

    @Override
    public void onResult(GatewayResult result) {
        Payment payment = payments.findByTransactionId(result.transactionId()).orElseThrow(() ->
                new BusinessRuleViolationException("این نتیجه از طرف درگاه پرداخت و برای تراکنش شناخته‌شده‌ای نیست."));
        if (!result.approved()) {
            fail(payment, result.failureReason());
            return;
        }
        if (payment.isSuccessful()) {
            throw new BusinessRuleViolationException("این پرداخت قبلاً با موفقیت ثبت شده است.");
        }
        Order order = orders.findById(payment.getOrderId())
                .orElseThrow(() -> new NotFoundException("سفارش مربوط به این پرداخت وجود ندارد."));
        if (!result.paidAmount().equals(order.getTotalAmount())) {
            fail(payment, "مبلغ پرداخت‌شده با مبلغ سفارش یکسان نیست.");
            return;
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
