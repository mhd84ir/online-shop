package org.example.repository.memory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import org.example.repository.Repository;

/** Keeps aggregates in a map in memory, in insertion order. */
abstract class InMemoryRepository<T> implements Repository<T> {

    private final Map<String, T> store = new LinkedHashMap<>();
    private final Function<T, String> idOf;

    InMemoryRepository(Function<T, String> idOf) {
        this.idOf = idOf;
    }

    @Override
    public Optional<T> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void save(T aggregate) {
        store.put(idOf.apply(aggregate), aggregate);
    }
}
