package org.example.repository;

import java.util.Optional;
import org.example.model.UserSession;

/** Storage of the sessions of logged-in users. */
public interface SessionRepository {

    Optional<UserSession> findById(String sessionId);

    void save(UserSession session);

    void remove(String sessionId);
}
