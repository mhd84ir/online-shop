package org.example.service;

import org.example.model.Product;

/** Finding a product by its id. */
public interface ProductLookup {

    /** The product; a missing one is a {@link org.example.model.exception.NotFoundException}. */
    Product getById(String productId);
}
