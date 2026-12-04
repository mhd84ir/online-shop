package org.example.service;

import java.util.List;
import org.example.model.Money;
import org.example.model.Order;
import org.example.model.UserSession;

/** Order registration and the order history of a logged-in customer. */
public interface OrderService {

    /** Turns the cart into an order awaiting payment; the cart is emptied because its content moved to the order. */
    Order startCheckout(UserSession session);

    Order selectShippingAddress(UserSession session, String orderId, String addressId);

    /** The amount to pay as computed by the system; it cannot be changed by the customer. */
    Money viewFinalAmount(UserSession session, String orderId);

    List<Order> listMyOrders(UserSession session);

    Order viewMyOrder(UserSession session, String orderId);
}
