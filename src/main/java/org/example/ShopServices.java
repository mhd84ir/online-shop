package org.example;

import java.util.List;
import org.example.repository.UserRepository;
import org.example.repository.memory.InMemoryCartRepository;
import org.example.repository.memory.InMemoryCategoryRepository;
import org.example.repository.memory.InMemoryOrderRepository;
import org.example.repository.memory.InMemoryPaymentRepository;
import org.example.repository.memory.InMemoryProductRepository;
import org.example.repository.memory.InMemoryRecoveryTokenRepository;
import org.example.repository.memory.InMemorySessionRepository;
import org.example.repository.memory.InMemoryUserRepository;
import org.example.service.AccessGuard;
import org.example.service.AccountLookup;
import org.example.service.AccountRegistration;
import org.example.service.AddressService;
import org.example.service.Authenticator;
import org.example.service.CartService;
import org.example.service.CategoryService;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.PasswordRecoveryService;
import org.example.service.PaymentGateway;
import org.example.service.PaymentResultHandler;
import org.example.service.PaymentService;
import org.example.service.Pbkdf2PasswordHasher;
import org.example.service.ProductService;
import org.example.service.ProfileService;
import org.example.service.ReviewService;
import org.example.service.SimulatedPaymentGateway;
import org.example.service.impl.AddressServiceImpl;
import org.example.service.impl.AuthServiceImpl;
import org.example.service.impl.PasswordRecoveryServiceImpl;
import org.example.service.impl.ProfileServiceImpl;
import org.example.service.impl.UserServiceImpl;
import org.example.service.payment.PaymentCheck;

/** The wired service objects of the shop. This is the composition root: the only place that knows the implementations. */
public record ShopServices(
        AccountRegistration registration,
        AccountLookup accounts,
        Authenticator authenticator,
        AccessGuard accessGuard,
        PasswordRecoveryService recovery,
        ProfileService profile,
        AddressService addresses,
        CategoryService categories,
        ProductService products,
        InventoryService inventory,
        CartService carts,
        OrderService orders,
        PaymentGateway gateway,
        PaymentService payments,
        PaymentResultHandler paymentResults,
        ReviewService reviews) {

    /** Builds every service on top of in-memory storage and the simulated payment gateway. */
    public static ShopServices inMemory() {
        return inMemory(new SimulatedPaymentGateway(), PaymentResultHandler.standardChecks());
    }

    /** Same wiring with another bank gateway and another set of rules for the gateway's results. */
    public static ShopServices inMemory(PaymentGateway gateway, List<PaymentCheck> paymentChecks) {
        UserRepository userRepository = new InMemoryUserRepository();
        UserServiceImpl accounts = new UserServiceImpl(new Pbkdf2PasswordHasher(), userRepository);
        AuthServiceImpl auth = new AuthServiceImpl(accounts, new InMemorySessionRepository());
        PasswordRecoveryService recovery =
                new PasswordRecoveryServiceImpl(accounts, accounts, new InMemoryRecoveryTokenRepository());
        ProfileService profile = new ProfileServiceImpl(auth, accounts);
        AddressService addresses = new AddressServiceImpl(auth, userRepository);
        CategoryService categories = new CategoryService(auth, new InMemoryCategoryRepository());
        InMemoryProductRepository productRepository = new InMemoryProductRepository();
        ProductService products = new ProductService(auth, categories, productRepository);
        InventoryService inventory = new InventoryService(auth, products, productRepository);
        CartService carts = new CartService(auth, products, new InMemoryCartRepository());
        InMemoryOrderRepository orderRepository = new InMemoryOrderRepository();
        OrderService orders = new OrderService(auth, carts, orderRepository);
        InMemoryPaymentRepository paymentRepository = new InMemoryPaymentRepository();
        PaymentService payments = new PaymentService(auth, orders, inventory, gateway, paymentRepository, orderRepository);
        PaymentResultHandler paymentResults = new PaymentResultHandler(paymentRepository, orderRepository, inventory,
                paymentChecks);
        gateway.setResultListener(paymentResults);
        ReviewService reviews = new ReviewService(auth, products, orders, productRepository);
        return new ShopServices(accounts, accounts, auth, auth, recovery, profile, addresses, categories, products,
                inventory, carts, orders, gateway, payments, paymentResults, reviews);
    }
}
