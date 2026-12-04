package org.example.service;

import java.util.List;
import org.example.model.Product;
import org.example.model.ProductFilter;
import org.example.model.ProductSortOption;

/** Browsing the catalog: what customers and guests may see. Inactive products never appear. */
public interface ProductCatalog {

    List<Product> listActiveProducts();

    Product getProductDetails(String productId);

    List<Product> listProductsOfCategory(String categoryId);

    /** The term is not empty and has at most 100 characters; an empty result means "nothing found". */
    List<Product> searchProducts(String term);

    List<Product> filterProducts(ProductFilter filter);

    List<Product> sortProducts(List<Product> products, ProductSortOption option);
}
