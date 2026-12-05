package org.example;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.example.cli.AddressCommands;
import org.example.cli.AuthCommands;
import org.example.cli.CartCommands;
import org.example.cli.CatalogCommands;
import org.example.cli.ConsoleIO;
import org.example.cli.CustomerMenu;
import org.example.cli.GuestMenu;
import org.example.cli.InventoryCommands;
import org.example.cli.ManagerMenu;
import org.example.cli.OrderCommands;
import org.example.cli.OrderManagementCommands;
import org.example.cli.ProductManagementCommands;
import org.example.cli.ProfileCommands;
import org.example.cli.SessionState;
import org.example.cli.ShopCli;
import org.example.service.SampleDataLoader;

/** Entry point: builds every service and screen, loads sample data and starts the terminal loop. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        ConsoleIO io = new ConsoleIO(System.in, new PrintStream(System.out, true, StandardCharsets.UTF_8));

        ShopServices services = ShopServices.inMemory();
        new SampleDataLoader(services.registration(), services.authenticator(), services.addresses(),
                services.categories(), services.productAdmin()).load();

        SessionState state = new SessionState();
        AddressCommands addressCommands = new AddressCommands(io, state, services.addresses());
        OrderCommands orderCommands = new OrderCommands(io, state, services.orders(), services.payments(), services.addresses(), addressCommands);
        AuthCommands authCommands =
                new AuthCommands(io, state, services.registration(), services.authenticator(), services.recovery());
        CatalogCommands catalogCommands = new CatalogCommands(io, state, services.catalog(), services.categories(),
                services.carts(), services.reviews());
        CartCommands cartCommands = new CartCommands(io, state, services.carts(), orderCommands);
        ProfileCommands profileCommands = new ProfileCommands(io, state, services.profile(), addressCommands);
        ShopCli cli = new ShopCli(io, state, List.of(
                new GuestMenu(io, authCommands, catalogCommands),
                new ManagerMenu(io,
                        new ProductManagementCommands(io, state, services.productAdmin(), services.categories()),
                        new InventoryCommands(io, state, services.inventory()),
                        new OrderManagementCommands(io, state, services.orderAdmin()),
                        catalogCommands, profileCommands, authCommands),
                new CustomerMenu(io, catalogCommands, cartCommands, orderCommands, profileCommands, authCommands)));

        io.println("فروشگاه اینترنتی — حساب‌های نمونه برای آزمایش:");
        io.println("  مدیر:  " + SampleDataLoader.MANAGER_LOGIN + " / " + SampleDataLoader.MANAGER_PASSWORD);
        io.println("  مشتری: " + SampleDataLoader.CUSTOMER_LOGIN + " / " + SampleDataLoader.CUSTOMER_PASSWORD);
        cli.run();
    }
}
