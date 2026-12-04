package org.example;

import org.example.service.PaymentGateway;
import org.example.service.SimulatedPaymentGateway;

class SimulatedPaymentGatewayContractTest extends PaymentGatewayContractTest {

    @Override
    PaymentGateway createGateway() {
        return new SimulatedPaymentGateway();
    }
}
