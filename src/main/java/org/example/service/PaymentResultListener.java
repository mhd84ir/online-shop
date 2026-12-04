package org.example.service;

import org.example.model.GatewayResult;

/** Receives the result a payment gateway reports to the shop. */
@FunctionalInterface
public interface PaymentResultListener {

    void onResult(GatewayResult result);
}
