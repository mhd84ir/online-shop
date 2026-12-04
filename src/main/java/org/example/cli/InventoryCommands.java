package org.example.cli;

import java.util.List;
import java.util.OptionalInt;
import org.example.cli.menu.Menu;
import org.example.model.Product;
import org.example.model.StockChange;
import org.example.service.InventoryManagement;

/** The manager's stock screens. */
public class InventoryCommands {

    private final ConsoleIO io;
    private final SessionState state;
    private final InventoryManagement inventoryService;

    public InventoryCommands(ConsoleIO io, SessionState state, InventoryManagement inventoryService) {
        this.io = io;
        this.state = state;
        this.inventoryService = inventoryService;
    }

    public void showMenu() {
        new Menu(io, "موجودی کالا")
                .beforeEachShow(this::printInventory)
                .item("افزایش موجودی", () -> changeStock(true))
                .item("کاهش موجودی", () -> changeStock(false))
                .item("سابقه‌ی تغییرات موجودی", this::showHistory)
                .loop();
    }

    private void printInventory() {
        io.title("موجودی انبار");
        List<Product> products = inventoryService.viewInventory(state.get());
        for (int i = 0; i < products.size(); i++) {
            Product product = products.get(i);
            io.println((i + 1) + ". " + product.getName() + " | موجودی: " + product.getStockQuantity()
                    + (product.isActive() ? "" : " | غیرفعال"));
        }
    }

    private Product pick(String prompt) {
        List<Product> products = inventoryService.viewInventory(state.get());
        OptionalInt index = io.chooseIndex(prompt, products.size());
        return index.isPresent() ? products.get(index.getAsInt()) : null;
    }

    private void changeStock(boolean increase) {
        Product product = pick(increase ? "شماره‌ی محصول برای افزایش موجودی" : "شماره‌ی محصول برای کاهش موجودی");
        if (product == null) {
            return;
        }
        int amount = io.readInt("مقدار");
        Product updated = increase
                ? inventoryService.increaseStock(state.get(), product.getId(), amount)
                : inventoryService.decreaseStock(state.get(), product.getId(), amount);
        io.success("موجودی جدید «" + updated.getName() + "»: " + updated.getStockQuantity());
    }

    private void showHistory() {
        Product product = pick("شماره‌ی محصول برای دیدن سابقه");
        if (product == null) {
            return;
        }
        List<StockChange> history = inventoryService.getStockHistory(state.get(), product.getId());
        io.title("سابقه‌ی موجودی «" + product.getName() + "»");
        if (history.isEmpty()) {
            io.println("تغییری ثبت نشده است.");
        }
        history.forEach(change -> io.println(ProductView.stockChange(change)));
    }
}
