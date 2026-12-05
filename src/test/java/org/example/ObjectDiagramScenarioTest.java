package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.example.model.CardInfo;
import org.example.model.Money;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.OrderStatus;
import org.example.model.Payment;
import org.example.model.PaymentStatus;
import org.example.model.Product;
import org.example.model.Review;
import org.example.model.ShippingAddress;
import org.example.model.StockChange;
import org.example.model.StockChangeReason;
import org.example.model.UserRole;
import org.example.model.UserSession;
import org.example.service.SampleDataLoader;
import org.junit.jupiter.api.Test;

/**
 * Runs the scenario that the object diagram of the design document shows and checks every value drawn in it:
 * the sample customer buys two mice, the first card is declined, the second one is approved, and the customer
 * reviews the product.
 */
class ObjectDiagramScenarioTest {

    @Test
    void stateAfterADeclinedAndAnApprovedPayment() {
        ShopFixture shop = new ShopFixture();
        UserSession customer = shop.auth.login(SampleDataLoader.CUSTOMER_LOGIN, SampleDataLoader.CUSTOMER_PASSWORD);
        Product mouse = shop.productNamed("MX Master");

        shop.carts.addToCart(customer, mouse.getId(), 2);
        Order order = shop.orders.startCheckout(customer);
        shop.orders.selectShippingAddress(customer, order.getId(), shop.firstAddress(customer).getId());

        shop.payments.initiatePayment(customer, order.getId());
        Payment declined = shop.payments.payWithCard(customer, order.getId(),
                CardInfo.of(ShopFixture.INSUFFICIENT_BALANCE_CARD));
        shop.payments.initiatePayment(customer, order.getId());
        Payment approved = shop.payments.payWithCard(customer, order.getId(), CardInfo.of(ShopFixture.SUCCESSFUL_CARD));
        Review review = shop.reviews.submitReview(customer, mouse.getId(), "بسیار راحت", 5);

        // the customer and the address
        assertEquals(UserRole.CUSTOMER, customer.getRole());
        assertEquals("خانه", shop.firstAddress(customer).getTitle());
        assertEquals("تهران", shop.firstAddress(customer).getCity());
        assertTrue(shop.carts.viewCart(customer).isEmpty());

        // the order and its single line
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(Money.of(9_800_000), order.getTotalAmount());
        assertEquals(2, order.getPayments().size());
        List<OrderItem> items = order.getItems();
        assertEquals(1, items.size());
        assertEquals(Money.of(4_900_000), items.get(0).unitPrice());
        assertEquals(2, items.get(0).quantity());
        assertEquals(Money.of(9_800_000), items.get(0).lineTotal());
        ShippingAddress destination = order.getShippingAddress().orElseThrow();
        assertEquals("مشتری نمونه", destination.recipientName());
        assertEquals("1234567890", destination.postalCode().value());

        // the two payment attempts
        assertEquals(PaymentStatus.FAILED, declined.getStatus());
        assertEquals("موجودی کارت کافی نیست.", declined.getFailureReason());
        assertEquals(PaymentStatus.SUCCESSFUL, approved.getStatus());
        assertNotEquals(declined.getTransactionId(), approved.getTransactionId());
        assertEquals(Money.of(9_800_000), approved.getAmount());

        // the product, its stock and its review
        assertEquals(18, mouse.getStockQuantity());
        assertEquals(2, mouse.getSoldCount());
        StockChange change = mouse.getStockHistory().get(mouse.getStockHistory().size() - 1);
        assertEquals(StockChangeReason.ORDER_PAID, change.getReason());
        assertEquals(20, change.getOldQuantity());
        assertEquals(18, change.getNewQuantity());
        assertEquals(5, review.getRating().value());
        assertEquals(5.0, mouse.getAverageRating());
        assertEquals(1, mouse.getReviews().size());
    }
}
