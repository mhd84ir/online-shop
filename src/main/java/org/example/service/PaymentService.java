package org.example.service;

import java.util.HashMap;
import java.util.Map;
import org.example.model.CardInfo;
import org.example.model.GatewayResult;
import org.example.model.Order;
import org.example.model.Payment;
import org.example.model.User;
import org.example.model.UserSession;
import org.example.model.exception.BusinessRuleViolationException;

/**
 * Starts payments of orders and verifies the results the gateway sends back.
 * The application wiring registers this service as the gateway's result listener.
 */
public class PaymentService implements PaymentResultListener {

    private final AuthService authService;
    private final OrderService orderService;
    private final InventoryService inventoryService;
    private final PaymentGateway gateway;
    private final Map<String, Payment> paymentsByTransactionId = new HashMap<>();
    private final Map<String, Order> ordersByTransactionId = new HashMap<>();

    public PaymentService(AuthService authService, OrderService orderService,
                          InventoryService inventoryService, PaymentGateway gateway) {
        this.authService = authService;
        this.orderService = orderService;
        this.inventoryService = inventoryService;
        this.gateway = gateway;
    }

    /** Opens a gateway transaction for the order's system-calculated total; an open attempt is reused. */
    public Payment initiatePayment(UserSession session, String orderId) {
        User customer = authService.requireCustomer(session);
        Order order = orderService.getOrderOf(customer, orderId);
        order.ensurePayable();
        inventoryService.ensureStockCovers(order);
        return order.findPendingPayment().orElseGet(() -> openNewPayment(order));
    }

    /** The customer enters the card on the gateway page; the gateway then reports its result to the shop. */
    public Payment payWithCard(UserSession session, String orderId, CardInfo card) {
        User customer = authService.requireCustomer(session);
        Order order = orderService.getOrderOf(customer, orderId);
        Payment payment = order.findPendingPayment()
                .orElseThrow(() -> new BusinessRuleViolationException("ابتدا باید پرداخت سفارش را آغاز کنید."));
        gateway.submitCard(payment.getTransactionId(), card);
        return payment;
    }

    /**
     * Receives the gateway's result. A failed result leaves the order payable; a successful one is accepted
     * only when it is known, not registered before, and for exactly the order's amount.
     */
    @Override
    public void onResult(GatewayResult result) {
        Payment payment = paymentsByTransactionId.get(result.transactionId());
        if (payment == null) {
            throw new BusinessRuleViolationException("این نتیجه از طرف درگاه پرداخت و برای تراکنش شناخته‌شده‌ای نیست.");
        }
        if (!result.approved()) {
            payment.markFailed(result.failureReason());
            return;
        }
        if (payment.isSuccessful()) {
            throw new BusinessRuleViolationException("این پرداخت قبلاً با موفقیت ثبت شده است.");
        }
        Order order = ordersByTransactionId.get(result.transactionId());
        if (!result.paidAmount().equals(order.getTotalAmount())) {
            payment.markFailed("مبلغ پرداخت‌شده با مبلغ سفارش یکسان نیست.");
            return;
        }
        try {
            inventoryService.deductStockForPaidOrder(order);
        } catch (BusinessRuleViolationException e) {
            payment.markFailed(e.getMessage());
            return;
        }
        payment.markSuccessful();
        order.markAsPaid();
    }

    private Payment openNewPayment(Order order) {
        String transactionId = gateway.createTransaction(order.getId(), order.getTotalAmount());
        Payment payment = new Payment(order.getId(), order.getTotalAmount(), transactionId);
        order.addPayment(payment);
        paymentsByTransactionId.put(transactionId, payment);
        ordersByTransactionId.put(transactionId, order);
        return payment;
    }
}
