package org.example.service;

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

/** Order registration for customers, and order management for the manager. */
public class OrderService {

    private final AuthService authService;
    private final CartService cartService;
    private final OrderRepository orders;

    public OrderService(AuthService authService, CartService cartService, OrderRepository orders) {
        this.authService = authService;
        this.cartService = cartService;
        this.orders = orders;
    }

    /** Turns the cart into an order awaiting payment; the cart is emptied because its content moved to the order. */
    public Order startCheckout(UserSession session) {
        User customer = authService.requireCustomer(session);
        Cart cart = cartService.cartOf(customer);
        Order order = Order.createFrom(cart);
        orders.save(order);
        cartService.clearCart(session);
        return order;
    }

    public Order selectShippingAddress(UserSession session, String orderId, String addressId) {
        User customer = authService.requireCustomer(session);
        Order order = getOrderOf(customer, orderId);
        order.assignShippingAddress(customer.findAddress(addressId).toShippingAddress());
        orders.save(order);
        return order;
    }

    /** The amount to pay as computed by the system; it cannot be changed by the customer. */
    public Money viewFinalAmount(UserSession session, String orderId) {
        return getOrderOf(authService.requireCustomer(session), orderId).getTotalAmount();
    }

    public List<Order> listMyOrders(UserSession session) {
        User customer = authService.requireCustomer(session);
        return orders.findAll().stream().filter(order -> order.belongsTo(customer.getId())).toList();
    }

    public Order viewMyOrder(UserSession session, String orderId) {
        return getOrderOf(authService.requireCustomer(session), orderId);
    }

    public List<Order> listAllOrders(UserSession session) {
        authService.requireManager(session);
        return orders.findAll();
    }

    public List<Order> filterOrdersByStatus(UserSession session, OrderStatus status) {
        if (status == null) {
            throw new ValidationException("وضعیت سفارش برای فیلتر مشخص نیست.");
        }
        return listAllOrders(session).stream().filter(order -> order.getStatus() == status).toList();
    }

    /** True when the customer has a paid order that contains the product. */
    public boolean hasPurchased(String customerId, String productId) {
        return orders.findAll().stream()
                .anyMatch(order -> order.belongsTo(customerId) && order.isPaid() && order.containsProduct(productId));
    }

    /** The order, provided it exists and belongs to the given customer. */
    public Order getOrderOf(User customer, String orderId) {
        Order order = orders.findById(orderId).orElseThrow(() -> new NotFoundException("سفارش مورد نظر وجود ندارد."));
        if (!order.belongsTo(customer.getId())) {
            throw new AccessDeniedException("این سفارش متعلق به شما نیست.");
        }
        return order;
    }
}
