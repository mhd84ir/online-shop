package org.example.repository.memory;

import org.example.model.Product;
import org.example.repository.ProductRepository;

/** In-memory storage of the products. */
public class InMemoryProductRepository extends InMemoryRepository<Product> implements ProductRepository {

    public InMemoryProductRepository() {
        super(Product::getId);
    }
}
