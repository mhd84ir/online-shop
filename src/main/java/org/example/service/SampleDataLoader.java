package org.example.service;

import java.util.List;
import org.example.model.Category;
import org.example.model.UserSession;

/** Fills the in-memory shop with a manager, a customer, categories and products so the CLI can be tried at once. */
public class SampleDataLoader {

    public static final String MANAGER_LOGIN = "manager@shop.ir";
    public static final String MANAGER_PASSWORD = "Manager1234";
    public static final String CUSTOMER_LOGIN = "customer@shop.ir";
    public static final String CUSTOMER_PASSWORD = "Customer1234";

    private final AccountRegistration registration;
    private final Authenticator authenticator;
    private final AddressService addressService;
    private final CategoryService categoryService;
    private final ProductService productService;
    private int imageCounter;

    public SampleDataLoader(AccountRegistration registration, Authenticator authenticator, AddressService addressService,
                            CategoryService categoryService, ProductService productService) {
        this.registration = registration;
        this.authenticator = authenticator;
        this.addressService = addressService;
        this.categoryService = categoryService;
        this.productService = productService;
    }

    public void load() {
        registration.registerManager(MANAGER_LOGIN, MANAGER_PASSWORD, "مدیر فروشگاه");
        registration.registerCustomer(CUSTOMER_LOGIN, CUSTOMER_PASSWORD);
        loadCatalog();
        loadCustomerAddress();
    }

    private void loadCatalog() {
        UserSession manager = authenticator.login(MANAGER_LOGIN, MANAGER_PASSWORD);
        Category laptops = categoryService.createCategory(manager, "لپ‌تاپ");
        Category phones = categoryService.createCategory(manager, "موبایل");
        Category accessories = categoryService.createCategory(manager, "لوازم جانبی");
        Category retired = categoryService.createCategory(manager, "کالاهای قدیمی");
        categoryService.deactivateCategory(manager, retired.getId());

        addProduct(manager, "لپ‌تاپ ایسوس Vivobook 15", "پردازنده Core i5، رم ۱۶ گیگابایت", "ایسوس", 32_000_000, 8, laptops);
        addProduct(manager, "لپ‌تاپ لنوو IdeaPad 3", "پردازنده Ryzen 5، حافظه ۵۱۲ گیگابایت", "لنوو", 27_500_000, 5, laptops);
        addProduct(manager, "لپ‌تاپ اپل MacBook Air", "تراشه M2، رم ۸ گیگابایت", "اپل", 68_000_000, 2, laptops);
        addProduct(manager, "گوشی سامسونگ Galaxy A55", "حافظه ۲۵۶ گیگابایت", "سامسونگ", 21_000_000, 15, phones);
        addProduct(manager, "گوشی شیائومی Redmi Note 13", "حافظه ۱۲۸ گیگابایت", "شیائومی", 12_500_000, 0, phones);
        addProduct(manager, "هدفون سونی WH-1000XM5", "هدفون بی‌سیم با حذف نویز", "سونی", 14_800_000, 10, accessories);
        addProduct(manager, "ماوس لاجیتک MX Master 3S", "ماوس بی‌سیم ارگونومیک", "لاجیتک", 4_900_000, 20, accessories);
        addProduct(manager, "کیبورد لاجیتک K380", "کیبورد بلوتوثی", "لاجیتک", 1_800_000, 12, accessories);
        addDiscontinuedProduct(manager, accessories);

        authenticator.logout(manager);
    }

    private void addProduct(UserSession manager, String name, String description, String brand,
                            long price, int stock, Category category) {
        productService.createProduct(manager,
                new ProductInput(name, description, brand, price, stock, category.getId(),
                        List.of("images/product-" + (++imageCounter) + ".jpg")));
    }

    /** One product that is no longer sold, to show that inactive products stay out of every customer list. */
    private void addDiscontinuedProduct(UserSession manager, Category category) {
        String name = "ماوس قدیمی لاجیتک M90";
        productService.createProduct(manager,
                new ProductInput(name, "مدل متوقف‌شده", "لاجیتک", 450_000, 3, category.getId(), List.of()));
        productService.listAllProducts(manager).stream()
                .filter(product -> product.getName().equals(name))
                .forEach(product -> productService.deactivateProduct(manager, product.getId()));
    }

    private void loadCustomerAddress() {
        UserSession customer = authenticator.login(CUSTOMER_LOGIN, CUSTOMER_PASSWORD);
        addressService.addAddress(customer, new AddressInput("مشتری نمونه", "09121234567", "ایران", "تهران",
                "خیابان ولیعصر، پلاک ۱۰", "1234567890", "خانه"));
        authenticator.logout(customer);
    }
}
