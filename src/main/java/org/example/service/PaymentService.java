package org.example.service;

import org.example.model.CardInfo;
import org.example.model.GatewayResult;
import org.example.model.Order;
import org.example.model.Payment;
import org.example.model.User;
import org.example.model.UserSession;
import org.example.model.exception.BusinessRuleViolationException;
import org.example.model.exception.NotFoundException;
import org.example.repository.OrderRepository;
import org.example.repository.PaymentRepository;

/**
 * Starts payments of orders and verifies the results the gateway sends back.
 * The application wiring registers this service as the gateway's result listener.
 */
public class PaymentService implements PaymentResultListener {

    private final AuthService authService;
    private final OrderService orderService;
    private final InventoryService inventoryService;
    private final CardPaymentGateway gateway;
    private final PaymentRepository payments;
    private final OrderRepository orders;

    public PaymentService(AuthService authService, OrderService orderService, InventoryService inventoryService,
                          CardPaymentGateway gateway, PaymentRepository payments, OrderRepository orders) {
        this.authService = authService;
        this.orderService = orderService;
        this.inventoryService = inventoryService;
        this.gateway = gateway;
        this.payments = payments;
        this.orders = orders;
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

    private Payment openNewPayment(Order order) {
        String transactionId = gateway.createTransaction(order.getId(), order.getTotalAmount());
        Payment payment = new Payment(order.getId(), order.getTotalAmount(), transactionId);
        order.addPayment(payment);
        payments.save(payment);
        orders.save(order);
        return payment;
    }
}
