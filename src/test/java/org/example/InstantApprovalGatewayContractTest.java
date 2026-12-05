package org.example;

import org.example.service.InstantApprovalGateway;
import org.example.service.PaymentGateway;

class InstantApprovalGatewayContractTest extends PaymentGatewayContractTest {

    @Override
    PaymentGateway createGateway() {
        return new InstantApprovalGateway();
    }
}
