package org.example.service.impl;

import java.util.List;
import org.example.model.Category;
import org.example.model.Money;
import org.example.model.Product;
import org.example.model.User;
import org.example.model.UserSession;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.example.repository.ProductRepository;
import org.example.service.AccessGuard;
import org.example.service.CategoryLookup;
import org.example.service.ProductAdministration;
import org.example.service.ProductInput;
import org.example.service.ProductLookup;

/** The manager's product management. */
public class ProductAdministrationService implements ProductAdministration {

    private final AccessGuard accessGuard;
    private final CategoryLookup categories;
    private final ProductLookup lookup;
    private final ProductRepository products;

    public ProductAdministrationService(AccessGuard accessGuard, CategoryLookup categories,
                                        ProductLookup lookup, ProductRepository products) {
        this.accessGuard = accessGuard;
        this.categories = categories;
        this.lookup = lookup;
        this.products = products;
    }

    @Override
    public Product createProduct(UserSession session, ProductInput input) {
        accessGuard.requireManager(session);
        Category category = findCategoryOfProduct(input.categoryId());
        Product product = new Product(input.name(), input.description(), input.brand(), Money.of(input.price()),
                input.stockQuantity(), category, input.imageUrls());
        products.save(product);
        return product;
    }

    @Override
    public Product updateProduct(UserSession session, String productId, ProductInput input) {
        User manager = accessGuard.requireManager(session);
        Product product = lookup.getById(productId);
        Category category = findCategoryOfProduct(input.categoryId());
        product.update(input.name(), input.description(), input.brand(), Money.of(input.price()),
                input.stockQuantity(), category, input.imageUrls(), manager.getId());
        products.save(product);
        return product;
    }

    @Override
    public Product deactivateProduct(UserSession session, String productId) {
        accessGuard.requireManager(session);
        Product product = lookup.getById(productId);
        product.deactivate();
        products.save(product);
        return product;
    }

    @Override
    public List<Product> listAllProducts(UserSession session) {
        accessGuard.requireManager(session);
        return products.findAll();
    }

    private Category findCategoryOfProduct(String categoryId) {
        if (categoryId == null || categoryId.isBlank()) {
            throw new ValidationException("هر محصول باید دسته‌بندی داشته باشد.");
        }
        try {
            return categories.getById(categoryId);
        } catch (NotFoundException e) {
            throw new ValidationException("دسته‌بندی انتخاب‌شده معتبر نیست.");
        }
    }
}
