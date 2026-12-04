package org.example.service.impl;

import java.util.List;
import org.example.model.Cart;
import org.example.model.Money;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.User;
import org.example.model.UserSession;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.example.repository.OrderRepository;
import org.example.service.AccessGuard;
import org.example.service.CartProvider;
import org.example.service.OrderAdministration;
import org.example.service.OrderLookup;
import org.example.service.OrderService;
import org.example.service.PurchaseHistory;

/** Order registration for customers, and order management for the manager. */
public class OrderServiceImpl implements OrderService, OrderAdministration, PurchaseHistory, OrderLookup {

    private final AccessGuard accessGuard;
    private final CartProvider cartProvider;
    private final OrderRepository orders;

    public OrderServiceImpl(AccessGuard accessGuard, CartProvider cartProvider, OrderRepository orders) {
        this.accessGuard = accessGuard;
        this.cartProvider = cartProvider;
        this.orders = orders;
    }

    /** Turns the cart into an order awaiting payment; the cart is emptied because its content moved to the order. */
    @Override
    public Order startCheckout(UserSession session) {
        User customer = accessGuard.requireCustomer(session);
        Cart cart = cartProvider.cartOf(customer);
        Order order = Order.createFrom(cart);
        orders.save(order);
        cartProvider.emptyCartOf(customer);
        return order;
    }

    @Override
    public Order selectShippingAddress(UserSession session, String orderId, String addressId) {
        User customer = accessGuard.requireCustomer(session);
        Order order = getOrderOf(customer, orderId);
        order.assignShippingAddress(customer.findAddress(addressId).toShippingAddress());
        orders.save(order);
        return order;
    }

    /** The amount to pay as computed by the system; it cannot be changed by the customer. */
    @Override
    public Money viewFinalAmount(UserSession session, String orderId) {
        return getOrderOf(accessGuard.requireCustomer(session), orderId).getTotalAmount();
    }

    @Override
    public List<Order> listMyOrders(UserSession session) {
        User customer = accessGuard.requireCustomer(session);
        return orders.findAll().stream().filter(order -> order.belongsTo(customer.getId())).toList();
    }

    @Override
    public Order viewMyOrder(UserSession session, String orderId) {
        return getOrderOf(accessGuard.requireCustomer(session), orderId);
    }

    @Override
    public List<Order> listAllOrders(UserSession session) {
        accessGuard.requireManager(session);
        return orders.findAll();
    }

    @Override
    public List<Order> filterOrdersByStatus(UserSession session, OrderStatus status) {
        if (status == null) {
            throw new ValidationException("وضعیت سفارش برای فیلتر مشخص نیست.");
        }
        return listAllOrders(session).stream().filter(order -> order.getStatus() == status).toList();
    }

    /** True when the customer has a paid order that contains the product. */
    @Override
    public boolean hasPurchased(String customerId, String productId) {
        return orders.findAll().stream()
                .anyMatch(order -> order.belongsTo(customerId) && order.isPaid() && order.containsProduct(productId));
    }

    /** The order, provided it exists and belongs to the given customer. */
    @Override
    public Order getOrderOf(User customer, String orderId) {
        Order order = orders.findById(orderId).orElseThrow(() -> new NotFoundException("سفارش مورد نظر وجود ندارد."));
        if (!order.belongsTo(customer.getId())) {
            throw new AccessDeniedException("این سفارش متعلق به شما نیست.");
        }
        return order;
    }
}
