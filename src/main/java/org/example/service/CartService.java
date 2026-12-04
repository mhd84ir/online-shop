package org.example.service;

import org.example.model.Cart;
import org.example.model.UserSession;

/** The shopping cart use cases of a logged-in customer. */
public interface CartService {

    Cart viewCart(UserSession session);

    Cart addToCart(UserSession session, String productId, int quantity);

    Cart changeQuantity(UserSession session, String productId, int newQuantity);

    Cart removeFromCart(UserSession session, String productId);

    Cart clearCart(UserSession session);
}
