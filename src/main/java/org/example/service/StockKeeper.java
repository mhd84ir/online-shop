package org.example.service;

import org.example.model.Order;

/** What the payment flow needs from the stock: check that an order can be served and take its quantities out. */
public interface StockKeeper {

    /** Fails when some line of the order can no longer be served from stock. */
    void ensureStockCovers(Order order);

    /** Takes the ordered quantities out of stock after a confirmed payment; all lines or none. */
    void deductStockForPaidOrder(Order order);
}
