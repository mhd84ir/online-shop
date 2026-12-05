package org.example.repository.memory;

import org.example.model.Order;
import org.example.repository.OrderRepository;

/** In-memory storage of the orders. */
public class InMemoryOrderRepository extends InMemoryRepository<Order> implements OrderRepository {

    public InMemoryOrderRepository() {
        super(Order::getId);
    }
}
