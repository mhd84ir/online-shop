package org.example.cli;

import org.example.model.Cart;
import org.example.model.CartItem;

/** Text of the shopping cart. */
public final class CartView {

    private CartView() {
    }

    public static String cart(Cart cart) {
        if (cart.isEmpty()) {
            return "سبد خرید شما خالی است.";
        }
        StringBuilder text = new StringBuilder();
        int number = 1;
        for (CartItem item : cart.getItems()) {
            text.append(number++).append(". ").append(item.getProduct().getName())
                    .append(" | ").append(TextFormat.money(item.getProduct().getPrice()))
                    .append(" × ").append(item.getQuantity())
                    .append(" = ").append(TextFormat.money(item.subtotal())).append('\n');
        }
        text.append("تعداد محصولات: ").append(cart.getItemCount())
                .append(" | تعداد کل اقلام: ").append(cart.getTotalQuantity()).append('\n');
        text.append("مبلغ کل: ").append(TextFormat.money(cart.getTotalAmount()));
        return text.toString();
    }
}
