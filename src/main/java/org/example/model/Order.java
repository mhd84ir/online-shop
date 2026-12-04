package org.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.example.model.exception.BusinessRuleViolationException;

/** A purchase made from a cart. Items and total are frozen when the order is created. */
public class Order {

    private final String id;
    private final String customerId;
    private final List<OrderItem> items;
    private final Money totalAmount;
    private ShippingAddress shippingAddress;
    private OrderStatus status;
    private final LocalDateTime createdAt;
    private final List<Payment> payments = new ArrayList<>();

    private Order(String customerId, List<OrderItem> items) {
        this.id = IdGenerator.newId();
        this.customerId = customerId;
        this.items = List.copyOf(items);
        this.totalAmount = items.stream().map(OrderItem::lineTotal).reduce(Money.ZERO, Money::plus);
        this.status = OrderStatus.PENDING_PAYMENT;
        this.createdAt = LocalDateTime.now();
    }

    /** Creates a pending order from a cart; the total is computed here, never taken from the caller. */
    public static Order createFrom(Cart cart) {
        if (cart.isEmpty()) {
            throw new BusinessRuleViolationException("سبد خرید خالی است و سفارشی ثبت نمی‌شود.");
        }
        List<OrderItem> snapshot = new ArrayList<>();
        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            if (!product.canBePurchased(cartItem.getQuantity())) {
                throw new BusinessRuleViolationException(
                        "محصول «" + product.getName() + "» دیگر به تعداد درخواستی موجود نیست.");
            }
            snapshot.add(new OrderItem(product.getId(), product.getName(), product.getPrice(), cartItem.getQuantity()));
        }
        return new Order(cart.getOwnerId(), snapshot);
    }

    public void assignShippingAddress(ShippingAddress address) {
        requirePendingPayment();
        this.shippingAddress = Validation.requireNonNull(address, "آدرس ارسال باید انتخاب شود.");
    }

    /** Checks that the order may be paid now: not paid yet and with a shipping address. */
    public void ensurePayable() {
        requirePendingPayment();
        if (shippingAddress == null) {
            throw new BusinessRuleViolationException("پیش از پرداخت باید آدرس ارسال انتخاب شود.");
        }
    }

    public void markAsPaid() {
        requirePendingPayment();
        this.status = OrderStatus.PAID;
    }

    public void addPayment(Payment payment) {
        payments.add(payment);
    }

    public Optional<Payment> findPendingPayment() {
        return payments.stream().filter(Payment::isPending).findFirst();
    }

    public boolean isPaid() {
        return status == OrderStatus.PAID;
    }

    public boolean belongsTo(String userId) {
        return customerId.equals(userId);
    }

    public boolean containsProduct(String productId) {
        return items.stream().anyMatch(item -> item.productId().equals(productId));
    }

    private void requirePendingPayment() {
        if (status == OrderStatus.PAID) {
            throw new BusinessRuleViolationException("این سفارش قبلاً پرداخت شده است.");
        }
    }

    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public Money getTotalAmount() {
        return totalAmount;
    }

    public Optional<ShippingAddress> getShippingAddress() {
        return Optional.ofNullable(shippingAddress);
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<Payment> getPayments() {
        return Collections.unmodifiableList(payments);
    }
}
