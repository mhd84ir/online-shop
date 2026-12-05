package org.example.service;

import java.util.Optional;
import org.example.model.User;

/** Looking accounts up and checking their passwords. */
public interface AccountLookup {

    User getById(String userId);

    /** Finds the account that uses the given e-mail or phone number; a malformed value matches nobody. */
    Optional<User> findByIdentifier(String identifier);

    boolean isPasswordCorrect(User user, String rawPassword);
}
