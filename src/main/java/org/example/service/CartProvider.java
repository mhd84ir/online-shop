package org.example.service;

import org.example.model.Cart;
import org.example.model.User;

/** What checkout needs from the carts: a customer's cart, and a way to empty it once it became an order. */
public interface CartProvider {

    /** The customer's cart; an empty one is created the first time it is needed. */
    Cart cartOf(User customer);

    void emptyCartOf(User customer);
}
