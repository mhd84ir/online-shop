package org.example.service;

import java.util.HashMap;
import java.util.Map;
import org.example.model.Cart;
import org.example.model.Product;
import org.example.model.User;
import org.example.model.UserSession;

/** The shopping cart use cases of a logged-in customer. */
public class CartService {

    private final AuthService authService;
    private final ProductService productService;
    private final Map<String, Cart> cartsByOwnerId = new HashMap<>();

    public CartService(AuthService authService, ProductService productService) {
        this.authService = authService;
        this.productService = productService;
    }

    public Cart viewCart(UserSession session) {
        return cartOf(authService.requireCustomer(session));
    }

    public Cart addToCart(UserSession session, String productId, int quantity) {
        Cart cart = cartOf(authService.requireCustomer(session));
        Product product = productService.getById(productId);
        cart.addProduct(product, quantity);
        return cart;
    }

    public Cart changeQuantity(UserSession session, String productId, int newQuantity) {
        Cart cart = cartOf(authService.requireCustomer(session));
        cart.changeQuantity(productId, newQuantity);
        return cart;
    }

    public Cart removeFromCart(UserSession session, String productId) {
        Cart cart = cartOf(authService.requireCustomer(session));
        cart.removeProduct(productId);
        return cart;
    }

    public Cart clearCart(UserSession session) {
        Cart cart = cartOf(authService.requireCustomer(session));
        cart.clear();
        return cart;
    }

    /** The customer's cart; an empty one is created the first time it is needed. */
    public Cart cartOf(User customer) {
        return cartsByOwnerId.computeIfAbsent(customer.getId(), Cart::new);
    }
}
