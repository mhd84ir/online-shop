package org.example.cli;

import java.util.List;

/** The main loop of the terminal application: shows the menu that fits who is logged in. */
public class ShopCli {

    private final ConsoleIO io;
    private final SessionState state;
    private final AuthCommands authCommands;
    private final CatalogCommands catalogCommands;
    private final CartCommands cartCommands;
    private final OrderCommands orderCommands;
    private final ProfileCommands profileCommands;
    private final ProductManagementCommands productManagementCommands;
    private final InventoryCommands inventoryCommands;
    private final OrderManagementCommands orderManagementCommands;

    public ShopCli(ConsoleIO io, SessionState state, AuthCommands authCommands, CatalogCommands catalogCommands,
                   CartCommands cartCommands, OrderCommands orderCommands, ProfileCommands profileCommands,
                   ProductManagementCommands productManagementCommands, InventoryCommands inventoryCommands,
                   OrderManagementCommands orderManagementCommands) {
        this.io = io;
        this.state = state;
        this.authCommands = authCommands;
        this.catalogCommands = catalogCommands;
        this.cartCommands = cartCommands;
        this.orderCommands = orderCommands;
        this.profileCommands = profileCommands;
        this.productManagementCommands = productManagementCommands;
        this.inventoryCommands = inventoryCommands;
        this.orderManagementCommands = orderManagementCommands;
    }

    public void run() {
        try {
            boolean running = true;
            while (running) {
                if (!state.isLoggedIn()) {
                    running = showGuestMenu();
                } else if (state.isManager()) {
                    running = showManagerMenu();
                } else {
                    running = showCustomerMenu();
                }
            }
        } catch (InputEndedException e) {
            io.blankLine();
        }
        io.println("به امید دیدار!");
    }

    private boolean showGuestMenu() {
        int choice = io.chooseOption("منوی مهمان",
                List.of("ثبت‌نام", "ورود به حساب کاربری", "فراموشی رمز عبور", "مشاهده‌ی فروشگاه"), "خروج از برنامه");
        switch (choice) {
            case 1 -> authCommands.register();
            case 2 -> authCommands.login();
            case 3 -> authCommands.recoverPassword();
            case 4 -> catalogCommands.showMenu();
            default -> {
                return false;
            }
        }
        return true;
    }

    private boolean showCustomerMenu() {
        int choice = io.chooseOption("منوی مشتری",
                List.of("فروشگاه (محصولات و دسته‌بندی‌ها)", "سبد خرید", "سفارش‌های من", "پروفایل و آدرس‌ها",
                        "خروج از حساب کاربری"), "خروج از برنامه");
        switch (choice) {
            case 1 -> catalogCommands.showMenu();
            case 2 -> cartCommands.showMenu();
            case 3 -> io.attempt(orderCommands::showOrders);
            case 4 -> profileCommands.showMenu();
            case 5 -> authCommands.logout();
            default -> {
                return false;
            }
        }
        return true;
    }

    private boolean showManagerMenu() {
        int choice = io.chooseOption("منوی مدیر فروشگاه",
                List.of("مدیریت محصولات و دسته‌بندی‌ها", "موجودی کالا", "مدیریت سفارش‌ها", "مشاهده‌ی فروشگاه",
                        "پروفایل", "خروج از حساب کاربری"), "خروج از برنامه");
        switch (choice) {
            case 1 -> productManagementCommands.showMenu();
            case 2 -> inventoryCommands.showMenu();
            case 3 -> orderManagementCommands.showMenu();
            case 4 -> catalogCommands.showMenu();
            case 5 -> profileCommands.showMenu();
            case 6 -> authCommands.logout();
            default -> {
                return false;
            }
        }
        return true;
    }
}
