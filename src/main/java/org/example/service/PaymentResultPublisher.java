package org.example.service;

/** The part of a payment gateway that reports bank results back to the shop. */
public interface PaymentResultPublisher {

    /** Sets who receives the results; a later call replaces the earlier listener. */
    void setResultListener(PaymentResultListener listener);
}
