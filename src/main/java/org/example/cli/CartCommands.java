package org.example.cli;

import java.util.OptionalInt;
import org.example.cli.menu.Menu;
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
        new Menu(io, "عملیات سبد خرید")
                .beforeEachShow(() -> {
                    io.title("سبد خرید");
                    io.println(CartView.cart(cartService.viewCart(state.get())));
                })
                .item("تغییر تعداد یک محصول", this::changeQuantity)
                .item("حذف یک محصول", this::removeProduct)
                .item("خالی کردن سبد خرید", this::clearCart)
                .item("شروع فرایند خرید و ثبت سفارش", orderCommands::checkout)
                .loop();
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
