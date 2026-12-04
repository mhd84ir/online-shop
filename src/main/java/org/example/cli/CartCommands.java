package org.example.cli;

import java.util.List;
import java.util.OptionalInt;
import org.example.model.Cart;
import org.example.model.CartItem;
import org.example.service.CartService;

/** Screens for viewing and changing the shopping cart. */
public class CartCommands {

    private final ConsoleIO io;
    private final SessionState state;
    private final CartService cartService;
    private final OrderCommands orderCommands;

    public CartCommands(ConsoleIO io, SessionState state, CartService cartService, OrderCommands orderCommands) {
        this.io = io;
        this.state = state;
        this.cartService = cartService;
        this.orderCommands = orderCommands;
    }

    public void showMenu() {
        while (true) {
            io.attempt(() -> {
                io.title("سبد خرید");
                io.println(ViewFormatter.cart(cartService.viewCart(state.get())));
            });
            int choice = io.chooseOption("عملیات سبد خرید",
                    List.of("تغییر تعداد یک محصول", "حذف یک محصول", "خالی کردن سبد خرید", "شروع فرایند خرید و ثبت سفارش"),
                    "بازگشت");
            switch (choice) {
                case 1 -> io.attempt(this::changeQuantity);
                case 2 -> io.attempt(this::removeProduct);
                case 3 -> io.attempt(this::clearCart);
                case 4 -> io.attempt(orderCommands::checkout);
                default -> {
                    return;
                }
            }
        }
    }

    private CartItem pickItem(String prompt) {
        Cart cart = cartService.viewCart(state.get());
        OptionalInt index = io.chooseIndex(prompt, cart.getItemCount());
        return index.isPresent() ? cart.getItems().get(index.getAsInt()) : null;
    }

    private void changeQuantity() {
        CartItem item = pickItem("شماره‌ی محصول برای تغییر تعداد");
        if (item == null) {
            return;
        }
        int quantity = io.readInt("تعداد جدید");
        cartService.changeQuantity(state.get(), item.getProduct().getId(), quantity);
        io.success("تعداد به‌روز شد.");
    }

    private void removeProduct() {
        CartItem item = pickItem("شماره‌ی محصول برای حذف");
        if (item == null) {
            return;
        }
        cartService.removeFromCart(state.get(), item.getProduct().getId());
        io.success("محصول از سبد خرید حذف شد.");
    }

    private void clearCart() {
        if (io.confirm("همه‌ی محصولات سبد خرید حذف شوند؟")) {
            cartService.clearCart(state.get());
            io.success("سبد خرید خالی شد.");
        }
    }
}
