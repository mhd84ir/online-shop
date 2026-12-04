package org.example.service;

import org.example.model.CardInfo;
import org.example.model.Order;
import org.example.model.Payment;
import org.example.model.User;
import org.example.model.UserSession;
import org.example.model.exception.BusinessRuleViolationException;
import org.example.repository.OrderRepository;
import org.example.repository.PaymentRepository;

/** Starts the payment of an order and lets the customer pay it through the gateway. */
public class PaymentService {

    private final AccessGuard accessGuard;
    private final OrderService orderService;
    private final InventoryService inventoryService;
    private final CardPaymentGateway gateway;
    private final PaymentRepository payments;
    private final OrderRepository orders;

    public PaymentService(AccessGuard accessGuard, OrderService orderService, InventoryService inventoryService,
                          CardPaymentGateway gateway, PaymentRepository payments, OrderRepository orders) {
        this.accessGuard = accessGuard;
        this.orderService = orderService;
        this.inventoryService = inventoryService;
        this.gateway = gateway;
        this.payments = payments;
        this.orders = orders;
    }

    /** Opens a gateway transaction for the order's system-calculated total; an open attempt is reused. */
    public Payment initiatePayment(UserSession session, String orderId) {
        User customer = accessGuard.requireCustomer(session);
        Order order = orderService.getOrderOf(customer, orderId);
        order.ensurePayable();
        inventoryService.ensureStockCovers(order);
        return order.findPendingPayment().orElseGet(() -> openNewPayment(order));
    }

    /**
     * The customer enters the card on the gateway page. The gateway reports its result to the
     * {@link PaymentResultHandler}, so the returned attempt already has its final status.
     */
    public Payment payWithCard(UserSession session, String orderId, CardInfo card) {
        User customer = accessGuard.requireCustomer(session);
        Order order = orderService.getOrderOf(customer, orderId);
        Payment payment = order.findPendingPayment()
                .orElseThrow(() -> new BusinessRuleViolationException("ابتدا باید پرداخت سفارش را آغاز کنید."));
        gateway.submitCard(payment.getTransactionId(), card);
        return payment;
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
