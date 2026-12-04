package org.example.repository.memory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.example.model.Cart;
import org.example.repository.CartRepository;

/** In-memory storage of the carts, keyed by the id of their owner. */
public class InMemoryCartRepository implements CartRepository {

    private final Map<String, Cart> cartsByOwnerId = new HashMap<>();

    @Override
    public Optional<Cart> findByOwnerId(String ownerId) {
        return Optional.ofNullable(cartsByOwnerId.get(ownerId));
    }

    @Override
    public void save(Cart cart) {
        cartsByOwnerId.put(cart.getOwnerId(), cart);
    }
}
