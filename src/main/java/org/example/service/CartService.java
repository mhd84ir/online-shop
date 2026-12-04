package org.example.service;

import org.example.model.Cart;
import org.example.model.Product;
import org.example.model.User;
import org.example.model.UserSession;
import org.example.repository.CartRepository;

/** The shopping cart use cases of a logged-in customer. */
public class CartService {

    private final AuthService authService;
    private final ProductService productService;
    private final CartRepository carts;

    public CartService(AuthService authService, ProductService productService, CartRepository carts) {
        this.authService = authService;
        this.productService = productService;
        this.carts = carts;
    }

    public Cart viewCart(UserSession session) {
        return cartOf(authService.requireCustomer(session));
    }

    public Cart addToCart(UserSession session, String productId, int quantity) {
        Cart cart = cartOf(authService.requireCustomer(session));
        Product product = productService.getById(productId);
        cart.addProduct(product, quantity);
        carts.save(cart);
        return cart;
    }

    public Cart changeQuantity(UserSession session, String productId, int newQuantity) {
        Cart cart = cartOf(authService.requireCustomer(session));
        cart.changeQuantity(productId, newQuantity);
        carts.save(cart);
        return cart;
    }

    public Cart removeFromCart(UserSession session, String productId) {
        Cart cart = cartOf(authService.requireCustomer(session));
        cart.removeProduct(productId);
        carts.save(cart);
        return cart;
    }

    public Cart clearCart(UserSession session) {
        Cart cart = cartOf(authService.requireCustomer(session));
        cart.clear();
        carts.save(cart);
        return cart;
    }

    /** The customer's cart; an empty one is created the first time it is needed. */
    public Cart cartOf(User customer) {
        return carts.findByOwnerId(customer.getId()).orElseGet(() -> {
            Cart cart = new Cart(customer.getId());
            carts.save(cart);
            return cart;
        });
    }
}
