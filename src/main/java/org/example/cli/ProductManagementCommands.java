package org.example.cli;

import java.util.Arrays;
import java.util.List;
import java.util.OptionalInt;
import org.example.model.Category;
import org.example.model.Product;
import org.example.service.CategoryService;
import org.example.service.ProductAdministration;
import org.example.service.ProductInput;

/** The manager's panel for products and categories. */
public class ProductManagementCommands {

    private final ConsoleIO io;
    private final SessionState state;
    private final ProductAdministration productAdmin;
    private final CategoryService categoryService;

    public ProductManagementCommands(ConsoleIO io, SessionState state, ProductAdministration productAdmin,
                                     CategoryService categoryService) {
        this.io = io;
        this.state = state;
        this.productAdmin = productAdmin;
        this.categoryService = categoryService;
    }

    public void showMenu() {
        while (true) {
            int choice = io.chooseOption("مدیریت محصولات و دسته‌بندی‌ها",
                    List.of("فهرست همه‌ی محصولات", "ایجاد محصول جدید", "ویرایش اطلاعات محصول", "غیرفعال کردن محصول",
                            "فهرست دسته‌بندی‌ها", "ایجاد دسته‌بندی", "غیرفعال کردن دسته‌بندی"), "بازگشت");
            switch (choice) {
                case 1 -> io.attempt(this::listProducts);
                case 2 -> io.attempt(this::createProduct);
                case 3 -> io.attempt(this::editProduct);
                case 4 -> io.attempt(this::deactivateProduct);
                case 5 -> io.attempt(this::listCategories);
                case 6 -> io.attempt(this::createCategory);
                case 7 -> io.attempt(this::deactivateCategory);
                default -> {
                    return;
                }
            }
        }
    }

    private List<Product> listProducts() {
        List<Product> products = productAdmin.listAllProducts(state.get());
        io.title("همه‌ی محصولات");
        for (int i = 0; i < products.size(); i++) {
            io.println((i + 1) + ". " + ViewFormatter.productLine(products.get(i)));
        }
        return products;
    }

    private void createProduct() {
        io.title("ایجاد محصول جدید");
        String name = io.readLine("نام محصول");
        String description = io.readLine("توضیحات");
        String brand = io.readLine("برند");
        long price = io.readLong("قیمت (تومان)");
        int stock = io.readInt("موجودی اولیه");
        Category category = pickCategory();
        String images = io.readLine("نشانی تصاویر (با ویرگول جدا کنید، اختیاری)");
        productAdmin.createProduct(state.get(), new ProductInput(name, description, brand, price, stock,
                category == null ? null : category.getId(), splitImages(images)));
        io.success("محصول ایجاد و در فروشگاه منتشر شد.");
    }

    private void editProduct() {
        List<Product> products = listProducts();
        OptionalInt index = io.chooseIndex("شماره‌ی محصول برای ویرایش", products.size());
        if (index.isEmpty()) {
            return;
        }
        Product product = products.get(index.getAsInt());
        io.println("برای نگه داشتن مقدار فعلی، خالی بگذارید.");
        String name = io.readLine("نام [" + product.getName() + "]");
        String description = io.readLine("توضیحات [" + product.getDescription() + "]");
        String brand = io.readLine("برند [" + product.getBrand() + "]");
        long price = io.readOptionalLong("قیمت [" + product.getPrice().amount() + "]").orElse(product.getPrice().amount());
        int stock = io.readOptionalInt("موجودی [" + product.getStockQuantity() + "]").orElse(product.getStockQuantity());
        io.println("دسته‌بندی فعلی: " + product.getCategory().getName());
        Category category = io.confirm("دسته‌بندی عوض شود؟") ? pickCategory() : product.getCategory();
        productAdmin.updateProduct(state.get(), product.getId(), new ProductInput(
                name.isEmpty() ? product.getName() : name,
                description.isEmpty() ? product.getDescription() : description,
                brand.isEmpty() ? product.getBrand() : brand,
                price, stock, category == null ? null : category.getId(), product.getImageUrls()));
        io.success("اطلاعات محصول به‌روز شد.");
    }

    private void deactivateProduct() {
        List<Product> products = listProducts();
        OptionalInt index = io.chooseIndex("شماره‌ی محصول برای غیرفعال کردن", products.size());
        if (index.isPresent() && io.confirm("این محصول غیرفعال شود؟ (سفارش‌های قبلی حفظ می‌شوند)")) {
            productAdmin.deactivateProduct(state.get(), products.get(index.getAsInt()).getId());
            io.success("محصول غیرفعال شد و دیگر در فروشگاه نمایش داده نمی‌شود.");
        }
    }

    private List<Category> listCategories() {
        List<Category> categories = categoryService.listAllCategories(state.get());
        io.title("دسته‌بندی‌ها");
        for (int i = 0; i < categories.size(); i++) {
            Category category = categories.get(i);
            io.println((i + 1) + ". " + category.getName() + (category.isActive() ? "" : " | غیرفعال"));
        }
        return categories;
    }

    private Category pickCategory() {
        List<Category> categories = listCategories();
        OptionalInt index = io.chooseIndex("شماره‌ی دسته‌بندی", categories.size());
        return index.isPresent() ? categories.get(index.getAsInt()) : null;
    }

    private void createCategory() {
        categoryService.createCategory(state.get(), io.readLine("نام دسته‌بندی"));
        io.success("دسته‌بندی ایجاد شد.");
    }

    private void deactivateCategory() {
        Category category = pickCategory();
        if (category != null) {
            categoryService.deactivateCategory(state.get(), category.getId());
            io.success("دسته‌بندی غیرفعال شد.");
        }
    }

    private static List<String> splitImages(String text) {
        return text.isBlank() ? List.of() : Arrays.stream(text.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}
