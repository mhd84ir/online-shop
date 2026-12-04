package org.example.service.impl;

import org.example.model.Cart;
import org.example.model.Product;
import org.example.model.User;
import org.example.model.UserSession;
import org.example.repository.CartRepository;
import org.example.service.AccessGuard;
import org.example.service.CartProvider;
import org.example.service.CartService;
import org.example.service.ProductLookup;

/** The shopping cart use cases of a logged-in customer. */
public class CartServiceImpl implements CartService, CartProvider {

    private final AccessGuard accessGuard;
    private final ProductLookup productService;
    private final CartRepository carts;

    public CartServiceImpl(AccessGuard accessGuard, ProductLookup productService, CartRepository carts) {
        this.accessGuard = accessGuard;
        this.productService = productService;
        this.carts = carts;
    }

    @Override
    public Cart viewCart(UserSession session) {
        return cartOf(accessGuard.requireCustomer(session));
    }

    @Override
    public Cart addToCart(UserSession session, String productId, int quantity) {
        Cart cart = cartOf(accessGuard.requireCustomer(session));
        Product product = productService.getById(productId);
        cart.addProduct(product, quantity);
        carts.save(cart);
        return cart;
    }

    @Override
    public Cart changeQuantity(UserSession session, String productId, int newQuantity) {
        Cart cart = cartOf(accessGuard.requireCustomer(session));
        cart.changeQuantity(productId, newQuantity);
        carts.save(cart);
        return cart;
    }

    @Override
    public Cart removeFromCart(UserSession session, String productId) {
        Cart cart = cartOf(accessGuard.requireCustomer(session));
        cart.removeProduct(productId);
        carts.save(cart);
        return cart;
    }

    @Override
    public Cart clearCart(UserSession session) {
        Cart cart = cartOf(accessGuard.requireCustomer(session));
        cart.clear();
        carts.save(cart);
        return cart;
    }

    /** The customer's cart; an empty one is created the first time it is needed. */
    @Override
    public Cart cartOf(User customer) {
        return carts.findByOwnerId(customer.getId()).orElseGet(() -> {
            Cart cart = new Cart(customer.getId());
            carts.save(cart);
            return cart;
        });
    }

    @Override
    public void emptyCartOf(User customer) {
        Cart cart = cartOf(customer);
        cart.clear();
        carts.save(cart);
    }
}
