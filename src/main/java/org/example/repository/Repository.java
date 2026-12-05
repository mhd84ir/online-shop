package org.example.repository;

import java.util.List;
import java.util.Optional;

/** The contract every aggregate store fulfils: look one up by id, list all, store one. */
public interface Repository<T> {

    /** The aggregate with this id; empty when the search completed and nothing matched. */
    Optional<T> findById(String id);

    List<T> findAll();

    /** Stores a new aggregate or replaces the stored one that has the same id. */
    void save(T aggregate);
}
