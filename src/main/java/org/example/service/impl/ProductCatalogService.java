package org.example.service.impl;

import java.util.ArrayList;
import java.util.List;
import org.example.model.Product;
import org.example.model.ProductFilter;
import org.example.model.ProductOrdering;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.example.model.filter.ProductCriterion;
import org.example.model.filter.SearchTermCriterion;
import org.example.repository.ProductRepository;
import org.example.service.CategoryLookup;
import org.example.service.ProductCatalog;
import org.example.service.ProductLookup;

/** Browsing, searching and filtering of the catalog. */
public class ProductCatalogService implements ProductCatalog, ProductLookup {

    public static final int MAX_SEARCH_TERM_LENGTH = 100;

    private final CategoryLookup categories;
    private final ProductRepository products;
    private final List<ProductOrdering> orderings;

    public ProductCatalogService(CategoryLookup categories, ProductRepository products,
                                 List<ProductOrdering> orderings) {
        this.categories = categories;
        this.products = products;
        this.orderings = List.copyOf(orderings);
    }

    @Override
    public List<Product> listActiveProducts() {
        return products.findAll().stream().filter(Product::isActive).toList();
    }

    @Override
    public Product getProductDetails(String productId) {
        return getById(productId);
    }

    @Override
    public List<Product> listProductsOfCategory(String categoryId) {
        categories.getById(categoryId);
        return listActiveProducts().stream()
                .filter(product -> product.getCategory().getId().equals(categoryId))
                .toList();
    }

    @Override
    public List<Product> searchProducts(String term) {
        if (term == null || term.isBlank()) {
            throw new ValidationException("عبارت جست‌وجو نباید خالی باشد.");
        }
        if (term.length() > MAX_SEARCH_TERM_LENGTH) {
            throw new ValidationException(
                    "عبارت جست‌وجو نباید بیشتر از " + MAX_SEARCH_TERM_LENGTH + " کاراکتر باشد.");
        }
        return filterActive(new SearchTermCriterion(term));
    }

    @Override
    public List<Product> filterProducts(ProductFilter filter) {
        filter.requireValidReferences(categories::getById);
        return listActiveProducts().stream().filter(filter::matches).toList();
    }

    @Override
    public List<Product> sortProducts(List<Product> toSort, ProductOrdering ordering) {
        if (ordering == null || !orderings.contains(ordering)) {
            throw new ValidationException("گزینه‌ی مرتب‌سازی نامعتبر است.");
        }
        List<Product> sorted = new ArrayList<>(toSort);
        sorted.sort(ordering.comparator());
        return sorted;
    }

    @Override
    public List<ProductOrdering> availableOrderings() {
        return orderings;
    }

    private List<Product> filterActive(ProductCriterion criterion) {
        return listActiveProducts().stream().filter(criterion::matches).toList();
    }

    @Override
    public Product getById(String productId) {
        return products.findById(productId).orElseThrow(() -> new NotFoundException("محصول مورد نظر وجود ندارد."));
    }
}
