package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.example.model.CardInfo;
import org.example.model.Order;
import org.example.model.Payment;
import org.example.model.PaymentStatus;
import org.example.model.UserSession;
import org.example.service.InstantApprovalGateway;
import org.example.service.PaymentResultHandler;
import org.example.service.payment.PaymentCheck;
import org.junit.jupiter.api.Test;

/** Shows that the payment flow is extended by adding classes, not by editing the services. */
class PaymentExtensibilityTest {

    @Test
    void anotherGatewayCanReplaceTheSimulatedOneWithoutChangingAnyClient() {
        ShopFixture shop = new ShopFixture(ShopServices.inMemory(new InstantApprovalGateway(),
                PaymentResultHandler.standardChecks()));
        UserSession ali = shop.customerWithAddress("ali@example.com");
        Order order = shop.pendingOrder(ali, shop.productNamed("Vivobook"), 1);
        shop.payments.initiatePayment(ali, order.getId());

        shop.payments.payWithCard(ali, order.getId(), CardInfo.of(ShopFixture.INSUFFICIENT_BALANCE_CARD));

        assertTrue(order.isPaid(), "this bank approves every card");
    }

    @Test
    void anExtraCheckCanVetoAPaymentWithoutTouchingThePaymentHandler() {
        List<PaymentCheck> checks = new ArrayList<>(PaymentResultHandler.standardChecks());
        checks.add((payment, order, result) -> Optional.of("blocked by an extra rule"));
        ShopFixture shop = new ShopFixture(ShopServices.inMemory(new InstantApprovalGateway(), checks));
        UserSession ali = shop.customerWithAddress("ali@example.com");
        Order order = shop.pendingOrder(ali, shop.productNamed("Vivobook"), 1);
        Payment payment = shop.payments.initiatePayment(ali, order.getId());

        shop.payments.payWithCard(ali, order.getId(), CardInfo.of(ShopFixture.SUCCESSFUL_CARD));

        assertEquals(PaymentStatus.FAILED, payment.getStatus());
        assertEquals("blocked by an extra rule", payment.getFailureReason());
        assertFalse(order.isPaid());
    }
}
