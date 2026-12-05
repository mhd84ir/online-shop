package org.example.cli;

import org.example.cli.menu.Menu;

/** What the store manager can do. */
public class ManagerMenu implements RoleMenu {

    private final ConsoleIO io;
    private final ProductManagementCommands productManagementCommands;
    private final InventoryCommands inventoryCommands;
    private final OrderManagementCommands orderManagementCommands;
    private final CatalogCommands catalogCommands;
    private final ProfileCommands profileCommands;
    private final AuthCommands authCommands;

    public ManagerMenu(ConsoleIO io, ProductManagementCommands productManagementCommands,
                       InventoryCommands inventoryCommands, OrderManagementCommands orderManagementCommands,
                       CatalogCommands catalogCommands, ProfileCommands profileCommands, AuthCommands authCommands) {
        this.io = io;
        this.productManagementCommands = productManagementCommands;
        this.inventoryCommands = inventoryCommands;
        this.orderManagementCommands = orderManagementCommands;
        this.catalogCommands = catalogCommands;
        this.profileCommands = profileCommands;
        this.authCommands = authCommands;
    }

    @Override
    public boolean appliesTo(SessionState state) {
        return state.isManager();
    }

    @Override
    public Menu build() {
        return new Menu(io, "منوی مدیر فروشگاه")
                .backLabel("خروج از برنامه")
                .item("مدیریت محصولات و دسته‌بندی‌ها", productManagementCommands::showMenu)
                .item("موجودی کالا", inventoryCommands::showMenu)
                .item("مدیریت سفارش‌ها", orderManagementCommands::showMenu)
                .item("مشاهده‌ی فروشگاه", catalogCommands::showMenu)
                .item("پروفایل", profileCommands::showMenu)
                .item("خروج از حساب کاربری", authCommands::logout);
    }
}
