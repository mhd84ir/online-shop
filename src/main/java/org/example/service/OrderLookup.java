package org.example.service;

import org.example.model.Order;
import org.example.model.User;

/** Finding an order that belongs to a given customer. */
public interface OrderLookup {

    /** The order, provided it exists and belongs to the given customer. */
    Order getOrderOf(User customer, String orderId);
}
