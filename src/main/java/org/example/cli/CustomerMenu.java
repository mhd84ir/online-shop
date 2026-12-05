package org.example.cli;

import org.example.cli.menu.Menu;

/** What a logged-in customer can do. */
public class CustomerMenu implements RoleMenu {

    private final ConsoleIO io;
    private final CatalogCommands catalogCommands;
    private final CartCommands cartCommands;
    private final OrderCommands orderCommands;
    private final ProfileCommands profileCommands;
    private final AuthCommands authCommands;

    public CustomerMenu(ConsoleIO io, CatalogCommands catalogCommands, CartCommands cartCommands,
                        OrderCommands orderCommands, ProfileCommands profileCommands, AuthCommands authCommands) {
        this.io = io;
        this.catalogCommands = catalogCommands;
        this.cartCommands = cartCommands;
        this.orderCommands = orderCommands;
        this.profileCommands = profileCommands;
        this.authCommands = authCommands;
    }

    @Override
    public boolean appliesTo(SessionState state) {
        return state.isLoggedIn() && !state.isManager();
    }

    @Override
    public Menu build() {
        return new Menu(io, "منوی مشتری")
                .backLabel("خروج از برنامه")
                .item("فروشگاه (محصولات و دسته‌بندی‌ها)", catalogCommands::showMenu)
                .item("سبد خرید", cartCommands::showMenu)
                .item("سفارش‌های من", orderCommands::showOrders)
                .item("پروفایل و آدرس‌ها", profileCommands::showMenu)
                .item("خروج از حساب کاربری", authCommands::logout);
    }
}
