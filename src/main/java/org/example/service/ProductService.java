package org.example.service;

import java.util.ArrayList;
import java.util.List;
import org.example.model.Category;
import org.example.model.Money;
import org.example.model.Product;
import org.example.model.ProductFilter;
import org.example.model.ProductSortOption;
import org.example.model.User;
import org.example.model.UserSession;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.example.repository.ProductRepository;

/** Browsing, searching and filtering of the catalog, and the manager's product management. */
public class ProductService {

    public static final int MAX_SEARCH_TERM_LENGTH = 100;

    private final AccessGuard accessGuard;
    private final CategoryService categoryService;
    private final ProductRepository products;

    public ProductService(AccessGuard accessGuard, CategoryService categoryService, ProductRepository products) {
        this.accessGuard = accessGuard;
        this.categoryService = categoryService;
        this.products = products;
    }

    public Product createProduct(UserSession session, ProductInput input) {
        accessGuard.requireManager(session);
        Category category = findCategoryOfProduct(input.categoryId());
        Product product = new Product(input.name(), input.description(), input.brand(), Money.of(input.price()),
                input.stockQuantity(), category, input.imageUrls());
        products.save(product);
        return product;
    }

    public Product updateProduct(UserSession session, String productId, ProductInput input) {
        User manager = accessGuard.requireManager(session);
        Product product = getById(productId);
        Category category = findCategoryOfProduct(input.categoryId());
        product.update(input.name(), input.description(), input.brand(), Money.of(input.price()),
                input.stockQuantity(), category, input.imageUrls(), manager.getId());
        products.save(product);
        return product;
    }

    /** Hides the product and makes it unpurchasable; past orders keep their own copy of its data. */
    public Product deactivateProduct(UserSession session, String productId) {
        accessGuard.requireManager(session);
        Product product = getById(productId);
        product.deactivate();
        products.save(product);
        return product;
    }

    /** Every product, including inactive ones, for the manager's panel. */
    public List<Product> listAllProducts(UserSession session) {
        accessGuard.requireManager(session);
        return products.findAll();
    }

    public List<Product> listActiveProducts() {
        return products.findAll().stream().filter(Product::isActive).toList();
    }

    public Product getProductDetails(String productId) {
        return getById(productId);
    }

    public List<Product> listProductsOfCategory(String categoryId) {
        categoryService.getById(categoryId);
        return listActiveProducts().stream()
                .filter(product -> product.getCategory().getId().equals(categoryId))
                .toList();
    }

    public List<Product> searchProducts(String term) {
        if (term == null || term.isBlank()) {
            throw new ValidationException("عبارت جست‌وجو نباید خالی باشد.");
        }
        if (term.length() > MAX_SEARCH_TERM_LENGTH) {
            throw new ValidationException(
                    "عبارت جست‌وجو نباید بیشتر از " + MAX_SEARCH_TERM_LENGTH + " کاراکتر باشد.");
        }
        return listActiveProducts().stream().filter(product -> product.matchesSearchTerm(term)).toList();
    }

    public List<Product> filterProducts(ProductFilter filter) {
        if (filter.categoryId() != null) {
            categoryService.getById(filter.categoryId());
        }
        return listActiveProducts().stream().filter(filter::matches).toList();
    }

    public List<Product> sortProducts(List<Product> products, ProductSortOption option) {
        if (option == null) {
            throw new ValidationException("گزینه‌ی مرتب‌سازی نامعتبر است.");
        }
        List<Product> sorted = new ArrayList<>(products);
        sorted.sort(option.comparator());
        return sorted;
    }

    public Product getById(String productId) {
        return products.findById(productId).orElseThrow(() -> new NotFoundException("محصول مورد نظر وجود ندارد."));
    }

    private Category findCategoryOfProduct(String categoryId) {
        if (categoryId == null || categoryId.isBlank()) {
            throw new ValidationException("هر محصول باید دسته‌بندی داشته باشد.");
        }
        try {
            return categoryService.getById(categoryId);
        } catch (NotFoundException e) {
            throw new ValidationException("دسته‌بندی انتخاب‌شده معتبر نیست.");
        }
    }
}
