package org.example.cli;

import java.util.Arrays;
import java.util.List;
import java.util.OptionalInt;
import java.util.OptionalLong;
import org.example.model.Category;
import org.example.model.Money;
import org.example.model.Product;
import org.example.model.ProductFilter;
import org.example.model.ProductSortOption;
import org.example.model.Rating;
import org.example.model.Review;
import org.example.service.CartService;
import org.example.service.CategoryService;
import org.example.service.ProductCatalog;
import org.example.service.ReviewService;

/** Screens for browsing the shop: product list, categories, search, filter, sort, details and reviews. */
public class CatalogCommands {

    private static final String NO_PRODUCT_FOUND = "محصولی یافت نشد.";

    private final ConsoleIO io;
    private final SessionState state;
    private final ProductCatalog productCatalog;
    private final CategoryService categoryService;
    private final CartService cartService;
    private final ReviewService reviewService;

    public CatalogCommands(ConsoleIO io, SessionState state, ProductCatalog productCatalog,
                           CategoryService categoryService, CartService cartService, ReviewService reviewService) {
        this.io = io;
        this.state = state;
        this.productCatalog = productCatalog;
        this.categoryService = categoryService;
        this.cartService = cartService;
        this.reviewService = reviewService;
    }

    public void showMenu() {
        while (true) {
            int choice = io.chooseOption("فروشگاه",
                    List.of("فهرست محصولات", "دسته‌بندی‌ها", "جست‌وجوی محصول", "فیلتر و مرتب‌سازی محصولات"), "بازگشت");
            switch (choice) {
                case 1 -> io.attempt(() -> showProducts(productCatalog.listActiveProducts()));
                case 2 -> io.attempt(this::browseCategories);
                case 3 -> io.attempt(this::search);
                case 4 -> io.attempt(this::filterAndSort);
                default -> {
                    return;
                }
            }
        }
    }

    private void showProducts(List<Product> products) {
        if (products.isEmpty()) {
            io.println(NO_PRODUCT_FOUND);
            return;
        }
        io.title("فهرست محصولات");
        for (int i = 0; i < products.size(); i++) {
            io.println((i + 1) + ". " + ViewFormatter.productLine(products.get(i)));
        }
        OptionalInt index = io.chooseIndex("شماره‌ی محصول برای دیدن جزئیات", products.size());
        if (index.isPresent()) {
            showDetails(products.get(index.getAsInt()));
        }
    }

    private void browseCategories() {
        List<Category> categories = categoryService.listActiveCategories();
        if (categories.isEmpty()) {
            io.println("دسته‌بندی فعالی وجود ندارد.");
            return;
        }
        io.title("دسته‌بندی‌ها");
        for (int i = 0; i < categories.size(); i++) {
            io.println((i + 1) + ". " + categories.get(i).getName());
        }
        OptionalInt index = io.chooseIndex("شماره‌ی دسته‌بندی", categories.size());
        if (index.isEmpty()) {
            return;
        }
        List<Product> products = productCatalog.listProductsOfCategory(categories.get(index.getAsInt()).getId());
        if (products.isEmpty()) {
            io.println("در این دسته‌بندی محصولی وجود ندارد.");
        } else {
            showProducts(products);
        }
    }

    private void search() {
        String term = io.readLine("عبارت جست‌وجو");
        showProducts(productCatalog.searchProducts(term));
    }

    private void filterAndSort() {
        ProductFilter filter = readFilter();
        List<Product> products = productCatalog.filterProducts(filter);
        if (products.isEmpty()) {
            io.println(NO_PRODUCT_FOUND);
            return;
        }
        ProductSortOption[] options = ProductSortOption.values();
        List<String> labels = Arrays.stream(options).map(ViewFormatter::sortOption).toList();
        int choice = io.chooseOption("مرتب‌سازی", labels, "بدون مرتب‌سازی");
        showProducts(choice == 0 ? products : productCatalog.sortProducts(products, options[choice - 1]));
    }

    private ProductFilter readFilter() {
        io.title("فیلتر محصولات (معیار اختیاری را خالی بگذارید؛ برای دسته‌بندی عدد 0 یعنی همه)");
        ProductFilter filter = ProductFilter.none();
        List<Category> categories = categoryService.listActiveCategories();
        for (int i = 0; i < categories.size(); i++) {
            io.println((i + 1) + ". " + categories.get(i).getName());
        }
        OptionalInt category = io.chooseIndex("دسته‌بندی", categories.size());
        if (category.isPresent()) {
            filter = filter.inCategory(categories.get(category.getAsInt()).getId());
        }
        OptionalLong min = io.readOptionalLong("حداقل قیمت");
        OptionalLong max = io.readOptionalLong("حداکثر قیمت");
        filter = filter.withPriceRange(min.isPresent() ? Money.of(min.getAsLong()) : null,
                max.isPresent() ? Money.of(max.getAsLong()) : null);
        String brand = io.readLine("برند");
        if (!brand.isEmpty()) {
            filter = filter.withBrand(brand);
        }
        OptionalInt rating = io.readOptionalInt("حداقل امتیاز (۱ تا ۵)");
        if (rating.isPresent()) {
            filter = filter.withMinRating(Rating.of(rating.getAsInt()));
        }
        if (io.confirm("فقط کالاهای موجود نمایش داده شود؟")) {
            filter = filter.availableOnly();
        }
        return filter;
    }

    private void showDetails(Product product) {
        while (true) {
            io.title("جزئیات محصول");
            io.println(ViewFormatter.productDetails(product));
            int choice = io.chooseOption("عملیات محصول",
                    List.of("افزودن به سبد خرید", "مشاهده نظرات", "ثبت نظر و امتیاز"), "بازگشت");
            switch (choice) {
                case 1 -> io.attempt(() -> addToCart(product));
                case 2 -> io.attempt(() -> showReviews(product));
                case 3 -> io.attempt(() -> submitReview(product));
                default -> {
                    return;
                }
            }
        }
    }

    private void addToCart(Product product) {
        int quantity = io.readInt("تعداد");
        cartService.addToCart(state.get(), product.getId(), quantity);
        io.success("محصول به سبد خرید اضافه شد.");
    }

    private void showReviews(Product product) {
        List<Review> reviews = reviewService.getProductReviews(product.getId());
        io.title("نظرات کاربران");
        if (reviews.isEmpty()) {
            io.println("هنوز نظری ثبت نشده است.");
            return;
        }
        reviews.forEach(review -> io.println(ViewFormatter.review(review)));
    }

    private void submitReview(Product product) {
        String text = io.readLine("متن نظر");
        int rating = io.readInt("امتیاز (۱ تا ۵)");
        reviewService.submitReview(state.get(), product.getId(), text, rating);
        io.success("نظر و امتیاز شما ثبت شد.");
    }
}
