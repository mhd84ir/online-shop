package org.example.service;

import java.util.List;
import org.example.model.Product;
import org.example.model.UserSession;

/** The manager's product management. Every operation needs a manager session. */
public interface ProductAdministration {

    Product createProduct(UserSession session, ProductInput input);

    Product updateProduct(UserSession session, String productId, ProductInput input);

    /** Hides the product and makes it unpurchasable; past orders keep their own copy of its data. */
    Product deactivateProduct(UserSession session, String productId);

    /** Every product, including inactive ones, for the manager's panel. */
    List<Product> listAllProducts(UserSession session);
}
