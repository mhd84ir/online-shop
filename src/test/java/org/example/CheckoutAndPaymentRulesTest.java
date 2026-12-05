package org.example;

import org.example.cli.OrderView;
import org.example.model.Address;
import org.example.model.CardInfo;
import org.example.model.GatewayResult;
import org.example.model.Money;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.Payment;
import org.example.model.PaymentStatus;
import org.example.model.Product;
import org.example.model.User;
import org.example.model.UserSession;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.AuthenticationRequiredException;
import org.example.model.exception.BusinessRuleViolationException;
import org.example.model.exception.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** User stories US-20 to US-27: checkout, payment, order history. */
class CheckoutAndPaymentRulesTest {

    private ShopFixture shop;
    private UserSession ali;
    private Product vivobook;
    private Product macbook;

    @BeforeEach
    void setUp() {
        shop = new ShopFixture();
        ali = shop.customerWithAddress("ali@example.com");
        vivobook = shop.productNamed("Vivobook");
        macbook = shop.productNamed("MacBook");
    }

    @Test
    void checkoutNeedsALoggedInCustomerAndANonEmptyCart() {
        assertThrows(AuthenticationRequiredException.class, () -> shop.orders.startCheckout(null));
        assertThrows(BusinessRuleViolationException.class, () -> shop.orders.startCheckout(ali));
    }

    @Test
    void checkoutFailsWhenAProductRanOutAfterItWasAddedToTheCart() {
        UserSession manager = shop.managerSession();
        shop.carts.addToCart(ali, macbook.getId(), 2);
        shop.inventory.decreaseStock(manager, macbook.getId(), 1);

        assertThrows(BusinessRuleViolationException.class, () -> shop.orders.startCheckout(ali));
    }

    @Test
    void checkoutCreatesAPendingOrderWithASystemComputedTotalAndEmptiesTheCart() {
        shop.carts.addToCart(ali, vivobook.getId(), 2);
        shop.carts.addToCart(ali, macbook.getId(), 1);

        Order order = shop.orders.startCheckout(ali);

        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
        assertEquals(2 * 32_000_000L + 68_000_000L, order.getTotalAmount().amount());
        assertTrue(shop.carts.viewCart(ali).isEmpty());
        assertEquals(order.getTotalAmount(), shop.orders.viewFinalAmount(ali, order.getId()));
    }

    @Test
    void theShippingAddressMustBelongToTheSameCustomer() {
        UserSession sara = shop.customerWithAddress("09123456780");
        Address alisAddress = shop.firstAddress(ali);
        shop.carts.addToCart(sara, shop.productNamed("IdeaPad").getId(), 1);
        Order saraOrder = shop.orders.startCheckout(sara);
        Order aliOrder = shop.pendingOrder(ali, vivobook, 1);

        assertThrows(NotFoundException.class,
                () -> shop.orders.selectShippingAddress(sara, saraOrder.getId(), alisAddress.getId()));
        assertThrows(AccessDeniedException.class,
                () -> shop.orders.selectShippingAddress(sara, aliOrder.getId(), alisAddress.getId()));
    }

    @Test
    void anOrderCannotBePaidBeforeAnAddressIsChosen() {
        shop.carts.addToCart(ali, vivobook.getId(), 1);
        Order order = shop.orders.startCheckout(ali);

        assertThrows(BusinessRuleViolationException.class, () -> shop.payments.initiatePayment(ali, order.getId()));
    }

    @Test
    void aSuccessfulPaymentMarksTheOrderPaidAndTakesTheStockOut() {
        int stockBefore = vivobook.getStockQuantity();

        Order order = shop.paidOrder(ali, vivobook, 2);

        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(stockBefore - 2, vivobook.getStockQuantity());
        assertEquals(2, vivobook.getSoldCount());
    }

    @Test
    void aFailedPaymentLeavesTheOrderPayableAndCanBeRetried() {
        Order order = shop.pendingOrder(ali, vivobook, 1);
        Payment first = shop.payments.initiatePayment(ali, order.getId());
        assertEquals(order.getTotalAmount(), first.getAmount());
        assertSame(first, shop.payments.initiatePayment(ali, order.getId()));

        shop.payments.payWithCard(ali, order.getId(), CardInfo.of(ShopFixture.INSUFFICIENT_BALANCE_CARD));

        assertEquals(PaymentStatus.FAILED, first.getStatus());
        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());

        Payment second = shop.payments.initiatePayment(ali, order.getId());
        assertNotSame(first, second);
        shop.payments.payWithCard(ali, order.getId(), CardInfo.of(ShopFixture.SUCCESSFUL_CARD));
        assertTrue(order.isPaid());
    }

    @Test
    void aMismatchedAmountIsRejectedAndNeverPaysTheOrder() {
        Order order = shop.pendingOrder(ali, vivobook, 1);
        Payment payment = shop.payments.initiatePayment(ali, order.getId());

        shop.payments.payWithCard(ali, order.getId(), CardInfo.of(ShopFixture.AMOUNT_MISMATCH_CARD));

        assertEquals(PaymentStatus.FAILED, payment.getStatus());
        assertFalse(order.isPaid());
    }

    @Test
    void aPaidOrderCannotBePaidAgainAndAResultIsRegisteredOnlyOnce() {
        Order order = shop.paidOrder(ali, vivobook, 2);
        Payment payment = order.getPayments().get(0);
        int stockAfterPayment = vivobook.getStockQuantity();

        assertThrows(BusinessRuleViolationException.class, () -> shop.payments.initiatePayment(ali, order.getId()));
        assertThrows(BusinessRuleViolationException.class, () -> shop.paymentResults
                .onResult(GatewayResult.approved(payment.getTransactionId(), order.getTotalAmount())));
        assertEquals(stockAfterPayment, vivobook.getStockQuantity());
    }

    @Test
    void resultsForUnknownTransactionsAreRejected() {
        assertThrows(BusinessRuleViolationException.class,
                () -> shop.paymentResults.onResult(GatewayResult.approved("TX-UNKNOWN", Money.of(1))));
    }

    @Test
    void cardNumbersAreNeverPrinted() {
        Order order = shop.paidOrder(ali, vivobook, 1);

        String text = OrderView.paymentReceipt(order, order.getPayments().get(0)) + OrderView.orderDetails(order);

        assertFalse(text.contains(ShopFixture.SUCCESSFUL_CARD));
        assertFalse(text.matches("(?s).*\\d{16}.*"), "no 16-digit number may be printed");
    }

    @Test
    void customersSeeOnlyTheirOwnOrdersWithStatus() {
        UserSession sara = shop.customer("09123456780");
        Order order = shop.paidOrder(ali, vivobook, 1);

        assertEquals(1, shop.orders.listMyOrders(ali).size());
        assertEquals(OrderStatus.PAID, shop.orders.listMyOrders(ali).get(0).getStatus());
        assertEquals(1, shop.orders.viewMyOrder(ali, order.getId()).getItems().size());
        assertThrows(AccessDeniedException.class, () -> shop.orders.viewMyOrder(sara, order.getId()));
        assertThrows(NotFoundException.class, () -> shop.orders.viewMyOrder(ali, "nope"));
    }
}
