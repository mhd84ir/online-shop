package org.example.repository.memory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.example.model.PasswordRecoveryToken;
import org.example.repository.RecoveryTokenRepository;

/** In-memory storage of the recovery tokens. */
public class InMemoryRecoveryTokenRepository implements RecoveryTokenRepository {

    private final Map<String, PasswordRecoveryToken> tokens = new HashMap<>();

    @Override
    public Optional<PasswordRecoveryToken> findByToken(String token) {
        return Optional.ofNullable(tokens.get(token));
    }

    @Override
    public void save(PasswordRecoveryToken token) {
        tokens.put(token.getToken(), token);
    }
}
