package org.example;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.example.cli.AddressCommands;
import org.example.cli.AuthCommands;
import org.example.cli.CartCommands;
import org.example.cli.CatalogCommands;
import org.example.cli.ConsoleIO;
import org.example.cli.InventoryCommands;
import org.example.cli.OrderCommands;
import org.example.cli.OrderManagementCommands;
import org.example.cli.ProductManagementCommands;
import org.example.cli.ProfileCommands;
import org.example.cli.SessionState;
import org.example.cli.ShopCli;
import org.example.service.AddressService;
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.CategoryService;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.PasswordHasher;
import org.example.service.PasswordRecoveryService;
import org.example.service.PaymentGateway;
import org.example.service.PaymentService;
import org.example.service.ProductService;
import org.example.service.ProfileService;
import org.example.service.ReviewService;
import org.example.service.SampleDataLoader;
import org.example.service.SimulatedPaymentGateway;
import org.example.service.UserService;

/** Entry point: builds every service and screen, loads sample data and starts the terminal loop. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        ConsoleIO io = new ConsoleIO(System.in, new PrintStream(System.out, true, StandardCharsets.UTF_8));

        PasswordHasher passwordHasher = new PasswordHasher();
        UserService userService = new UserService(passwordHasher);
        AuthService authService = new AuthService(userService);
        PasswordRecoveryService recoveryService = new PasswordRecoveryService(userService);
        ProfileService profileService = new ProfileService(authService, userService);
        AddressService addressService = new AddressService(authService);
        CategoryService categoryService = new CategoryService(authService);
        ProductService productService = new ProductService(authService, categoryService);
        InventoryService inventoryService = new InventoryService(authService, productService);
        CartService cartService = new CartService(authService, productService);
        OrderService orderService = new OrderService(authService, cartService);
        PaymentGateway paymentGateway = new SimulatedPaymentGateway();
        PaymentService paymentService = new PaymentService(authService, orderService, inventoryService, paymentGateway);
        paymentGateway.setResultListener(paymentService);
        ReviewService reviewService = new ReviewService(authService, productService, orderService);

        new SampleDataLoader(userService, authService, addressService, categoryService, productService).load();

        SessionState state = new SessionState();
        AddressCommands addressCommands = new AddressCommands(io, state, addressService);
        OrderCommands orderCommands = new OrderCommands(io, state, orderService, paymentService, addressService, addressCommands);
        ShopCli cli = new ShopCli(io, state,
                new AuthCommands(io, state, userService, authService, recoveryService),
                new CatalogCommands(io, state, productService, categoryService, cartService, reviewService),
                new CartCommands(io, state, cartService, orderCommands),
                orderCommands,
                new ProfileCommands(io, state, profileService, addressCommands),
                new ProductManagementCommands(io, state, productService, categoryService),
                new InventoryCommands(io, state, inventoryService),
                new OrderManagementCommands(io, state, orderService));

        io.println("فروشگاه اینترنتی — حساب‌های نمونه برای آزمایش:");
        io.println("  مدیر:  " + SampleDataLoader.MANAGER_LOGIN + " / " + SampleDataLoader.MANAGER_PASSWORD);
        io.println("  مشتری: " + SampleDataLoader.CUSTOMER_LOGIN + " / " + SampleDataLoader.CUSTOMER_PASSWORD);
        cli.run();
    }
}
