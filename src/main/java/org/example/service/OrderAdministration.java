package org.example.service;

import java.util.List;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.UserSession;

/** The manager's view of all orders. Every operation needs a manager session. */
public interface OrderAdministration {

    List<Order> listAllOrders(UserSession session);

    List<Order> filterOrdersByStatus(UserSession session, OrderStatus status);
}
