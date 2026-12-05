package org.example.repository.memory;

import org.example.model.User;
import org.example.repository.UserRepository;

/** In-memory storage of the users. */
public class InMemoryUserRepository extends InMemoryRepository<User> implements UserRepository {

    public InMemoryUserRepository() {
        super(User::getId);
    }
}
