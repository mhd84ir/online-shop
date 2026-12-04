package org.example.service.impl;

import java.util.List;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.Product;
import org.example.model.StockChange;
import org.example.model.User;
import org.example.model.UserSession;
import org.example.model.exception.BusinessRuleViolationException;
import org.example.repository.ProductRepository;
import org.example.service.AccessGuard;
import org.example.service.InventoryManagement;
import org.example.service.ProductLookup;
import org.example.service.StockKeeper;

/** Lets the manager see and change stock levels; every change is recorded in the product's history. */
public class InventoryServiceImpl implements InventoryManagement, StockKeeper {

    private final AccessGuard accessGuard;
    private final ProductLookup productLookup;
    private final ProductRepository products;

    public InventoryServiceImpl(AccessGuard accessGuard, ProductLookup productLookup, ProductRepository products) {
        this.accessGuard = accessGuard;
        this.productLookup = productLookup;
        this.products = products;
    }

    @Override
    public List<Product> viewInventory(UserSession session) {
        accessGuard.requireManager(session);
        return products.findAll();
    }

    @Override
    public Product increaseStock(UserSession session, String productId, int amount) {
        User manager = accessGuard.requireManager(session);
        Product product = productLookup.getById(productId);
        product.increaseStock(amount, manager.getId());
        products.save(product);
        return product;
    }

    @Override
    public Product decreaseStock(UserSession session, String productId, int amount) {
        User manager = accessGuard.requireManager(session);
        Product product = productLookup.getById(productId);
        product.decreaseStock(amount, manager.getId());
        products.save(product);
        return product;
    }

    @Override
    public List<StockChange> getStockHistory(UserSession session, String productId) {
        accessGuard.requireManager(session);
        return productLookup.getById(productId).getStockHistory();
    }

    /** Fails when some line of the order can no longer be served from stock. */
    @Override
    public void ensureStockCovers(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = productLookup.getById(item.productId());
            if (product.getStockQuantity() < item.quantity()) {
                throw new BusinessRuleViolationException(
                        "موجودی محصول «" + product.getName() + "» برای این سفارش کافی نیست.");
            }
        }
    }

    /** Takes the ordered quantities out of stock after a confirmed payment; all lines or none. */
    @Override
    public void deductStockForPaidOrder(Order order) {
        ensureStockCovers(order);
        for (OrderItem item : order.getItems()) {
            Product product = productLookup.getById(item.productId());
            product.sell(item.quantity(), order.getCustomerId());
            products.save(product);
        }
    }
}
