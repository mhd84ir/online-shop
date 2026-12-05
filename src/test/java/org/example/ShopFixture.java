package org.example;

import java.util.List;
import org.example.model.Address;
import org.example.model.CardInfo;
import org.example.model.Order;
import org.example.model.Product;
import org.example.model.UserSession;
import org.example.service.AccountLookup;
import org.example.service.AccountRegistration;
import org.example.service.AddressInput;
import org.example.service.AddressService;
import org.example.service.Authenticator;
import org.example.service.CartService;
import org.example.service.CategoryService;
import org.example.service.InventoryManagement;
import org.example.service.OrderAdministration;
import org.example.service.OrderService;
import org.example.service.PasswordHasher;
import org.example.service.PasswordRecoveryService;
import org.example.service.PaymentResultHandler;
import org.example.service.PaymentService;
import org.example.service.Pbkdf2PasswordHasher;
import org.example.service.ProductAdministration;
import org.example.service.ProductCatalog;
import org.example.service.ProfileService;
import org.example.service.ReviewService;
import org.example.service.SampleDataLoader;

/** A freshly wired shop with the sample data loaded, plus shortcuts for the scenarios the tests need. */
final class ShopFixture {

    static final String CUSTOMER_PASSWORD = "Secret123";
    static final String SUCCESSFUL_CARD = "6037991112345678";
    static final String INSUFFICIENT_BALANCE_CARD = "6037991100000000";
    static final String AMOUNT_MISMATCH_CARD = "6037991100009999";

    final ShopServices services;
    final PasswordHasher hasher = new Pbkdf2PasswordHasher();
    final AccountRegistration registration;
    final AccountLookup accounts;
    final Authenticator auth;
    final PasswordRecoveryService recovery;
    final ProfileService profile;
    final AddressService addresses;
    final CategoryService categories;
    final ProductCatalog catalog;
    final ProductAdministration productAdmin;
    final InventoryManagement inventory;
    final CartService carts;
    final OrderService orders;
    final OrderAdministration orderAdmin;
    final PaymentService payments;
    final PaymentResultHandler paymentResults;
    final ReviewService reviews;

    ShopFixture() {
        this(ShopServices.inMemory());
    }

    ShopFixture(ShopServices services) {
        this.services = services;
        registration = services.registration();
        accounts = services.accounts();
        auth = services.authenticator();
        recovery = services.recovery();
        profile = services.profile();
        addresses = services.addresses();
        categories = services.categories();
        catalog = services.catalog();
        productAdmin = services.productAdmin();
        inventory = services.inventory();
        carts = services.carts();
        orders = services.orders();
        orderAdmin = services.orderAdmin();
        payments = services.payments();
        paymentResults = services.paymentResults();
        reviews = services.reviews();
        new SampleDataLoader(registration, auth, addresses, categories, productAdmin).load();
    }

    UserSession managerSession() {
        return auth.login(SampleDataLoader.MANAGER_LOGIN, SampleDataLoader.MANAGER_PASSWORD);
    }

    /** Registers a new customer, logs in and gives the customer one address. */
    UserSession customerWithAddress(String identifier) {
        UserSession session = customer(identifier);
        addresses.addAddress(session, validAddress());
        return session;
    }

    UserSession customer(String identifier) {
        registration.registerCustomer(identifier, CUSTOMER_PASSWORD);
        return auth.login(identifier, CUSTOMER_PASSWORD);
    }

    static AddressInput validAddress() {
        return new AddressInput("Ali", "09121112233", "ایران", "تهران", "ولیعصر", "1234567890", "خانه");
    }

    Product productNamed(String fragment) {
        return catalog.searchProducts(fragment).get(0);
    }

    Address firstAddress(UserSession session) {
        return addresses.listAddresses(session).get(0);
    }

    /** Puts the products in the cart, starts checkout and selects the customer's first address. */
    Order pendingOrder(UserSession session, Product product, int quantity) {
        carts.addToCart(session, product.getId(), quantity);
        Order order = orders.startCheckout(session);
        orders.selectShippingAddress(session, order.getId(), firstAddress(session).getId());
        return order;
    }

    Order paidOrder(UserSession session, Product product, int quantity) {
        Order order = pendingOrder(session, product, quantity);
        payments.initiatePayment(session, order.getId());
        payments.payWithCard(session, order.getId(), CardInfo.of(SUCCESSFUL_CARD));
        return order;
    }

    List<Product> activeProducts() {
        return catalog.listActiveProducts();
    }
}
