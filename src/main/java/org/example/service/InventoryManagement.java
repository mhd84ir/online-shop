package org.example.service;

import java.util.List;
import org.example.model.Product;
import org.example.model.StockChange;
import org.example.model.UserSession;

/** The manager's view of the stock and the changes the manager makes; every change is recorded. */
public interface InventoryManagement {

    List<Product> viewInventory(UserSession session);

    Product increaseStock(UserSession session, String productId, int amount);

    /** A decrease that would take the stock below zero is refused. */
    Product decreaseStock(UserSession session, String productId, int amount);

    List<StockChange> getStockHistory(UserSession session, String productId);
}
