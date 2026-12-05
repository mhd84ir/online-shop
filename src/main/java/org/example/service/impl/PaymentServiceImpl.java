package org.example.service.impl;

import org.example.model.CardInfo;
import org.example.model.Order;
import org.example.model.Payment;
import org.example.model.User;
import org.example.model.UserSession;
import org.example.model.exception.BusinessRuleViolationException;
import org.example.repository.OrderRepository;
import org.example.repository.PaymentRepository;
import org.example.service.AccessGuard;
import org.example.service.CardPaymentGateway;
import org.example.service.OrderLookup;
import org.example.service.PaymentResultHandler;
import org.example.service.PaymentService;
import org.example.service.StockKeeper;

/** Starts the payment of an order and lets the customer pay it through the gateway. */
public class PaymentServiceImpl implements PaymentService {

    private final AccessGuard accessGuard;
    private final OrderLookup orderLookup;
    private final StockKeeper stockKeeper;
    private final CardPaymentGateway gateway;
    private final PaymentRepository payments;
    private final OrderRepository orders;

    public PaymentServiceImpl(AccessGuard accessGuard, OrderLookup orderLookup, StockKeeper stockKeeper,
                          CardPaymentGateway gateway, PaymentRepository payments, OrderRepository orders) {
        this.accessGuard = accessGuard;
        this.orderLookup = orderLookup;
        this.stockKeeper = stockKeeper;
        this.gateway = gateway;
        this.payments = payments;
        this.orders = orders;
    }

    /** Opens a gateway transaction for the order's system-calculated total; an open attempt is reused. */
    @Override
    public Payment initiatePayment(UserSession session, String orderId) {
        User customer = accessGuard.requireCustomer(session);
        Order order = orderLookup.getOrderOf(customer, orderId);
        order.ensurePayable();
        stockKeeper.ensureStockCovers(order);
        return order.findPendingPayment().orElseGet(() -> openNewPayment(order));
    }

    /**
     * The customer enters the card on the gateway page. The gateway reports its result to the
     * {@link PaymentResultHandler}, so the returned attempt already has its final status.
     */
    @Override
    public Payment payWithCard(UserSession session, String orderId, CardInfo card) {
        User customer = accessGuard.requireCustomer(session);
        Order order = orderLookup.getOrderOf(customer, orderId);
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
