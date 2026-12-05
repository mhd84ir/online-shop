package org.example.repository;

import java.util.Optional;
import org.example.model.PasswordRecoveryToken;

/** Storage of the password recovery tokens that were handed out. */
public interface RecoveryTokenRepository {

    Optional<PasswordRecoveryToken> findByToken(String token);

    void save(PasswordRecoveryToken token);
}
