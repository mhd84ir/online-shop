package org.example.service;

import java.util.List;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.Product;
import org.example.model.StockChange;
import org.example.model.User;
import org.example.model.UserSession;
import org.example.model.exception.BusinessRuleViolationException;
import org.example.repository.ProductRepository;

/** Lets the manager see and change stock levels; every change is recorded in the product's history. */
public class InventoryService {

    private final AuthService authService;
    private final ProductService productService;
    private final ProductRepository products;

    public InventoryService(AuthService authService, ProductService productService, ProductRepository products) {
        this.authService = authService;
        this.productService = productService;
        this.products = products;
    }

    public List<Product> viewInventory(UserSession session) {
        return productService.listAllProducts(session);
    }

    public Product increaseStock(UserSession session, String productId, int amount) {
        User manager = authService.requireManager(session);
        Product product = productService.getById(productId);
        product.increaseStock(amount, manager.getId());
        products.save(product);
        return product;
    }

    public Product decreaseStock(UserSession session, String productId, int amount) {
        User manager = authService.requireManager(session);
        Product product = productService.getById(productId);
        product.decreaseStock(amount, manager.getId());
        products.save(product);
        return product;
    }

    public List<StockChange> getStockHistory(UserSession session, String productId) {
        authService.requireManager(session);
        return productService.getById(productId).getStockHistory();
    }

    /** Fails when some line of the order can no longer be served from stock. */
    public void ensureStockCovers(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = productService.getById(item.productId());
            if (product.getStockQuantity() < item.quantity()) {
                throw new BusinessRuleViolationException(
                        "موجودی محصول «" + product.getName() + "» برای این سفارش کافی نیست.");
            }
        }
    }

    /** Takes the ordered quantities out of stock after a confirmed payment; all lines or none. */
    public void deductStockForPaidOrder(Order order) {
        ensureStockCovers(order);
        for (OrderItem item : order.getItems()) {
            Product product = productService.getById(item.productId());
            product.sell(item.quantity(), order.getCustomerId());
            products.save(product);
        }
    }
}
