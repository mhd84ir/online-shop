package org.example.repository;

import java.util.Optional;
import org.example.model.Cart;

/** Storage of the shopping carts; every customer owns at most one. */
public interface CartRepository {

    Optional<Cart> findByOwnerId(String ownerId);

    void save(Cart cart);
}
