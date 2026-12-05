package org.example.service;

/**
 * The external bank payment system, seen as three small roles. The shop's payment service only needs
 * {@link CardPaymentGateway}; the application wiring uses {@link PaymentResultPublisher}.
 */
public interface PaymentGateway extends CardPaymentGateway, PaymentResultPublisher {
}
