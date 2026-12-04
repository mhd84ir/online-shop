package org.example.cli;

import org.example.cli.menu.Menu;

/** What a visitor who is not logged in can do. */
public class GuestMenu implements RoleMenu {

    private final ConsoleIO io;
    private final AuthCommands authCommands;
    private final CatalogCommands catalogCommands;

    public GuestMenu(ConsoleIO io, AuthCommands authCommands, CatalogCommands catalogCommands) {
        this.io = io;
        this.authCommands = authCommands;
        this.catalogCommands = catalogCommands;
    }

    @Override
    public boolean appliesTo(SessionState state) {
        return !state.isLoggedIn();
    }

    @Override
    public Menu build() {
        return new Menu(io, "منوی مهمان")
                .backLabel("خروج از برنامه")
                .item("ثبت‌نام", authCommands::register)
                .item("ورود به حساب کاربری", authCommands::login)
                .item("فراموشی رمز عبور", authCommands::recoverPassword)
                .item("مشاهده‌ی فروشگاه", catalogCommands::showMenu);
    }
}
