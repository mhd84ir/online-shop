package org.example.repository.memory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.example.model.UserSession;
import org.example.repository.SessionRepository;

/** In-memory storage of the active sessions. */
public class InMemorySessionRepository implements SessionRepository {

    private final Map<String, UserSession> sessionsById = new HashMap<>();

    @Override
    public Optional<UserSession> findById(String sessionId) {
        return Optional.ofNullable(sessionsById.get(sessionId));
    }

    @Override
    public void save(UserSession session) {
        sessionsById.put(session.getId(), session);
    }

    @Override
    public void remove(String sessionId) {
        sessionsById.remove(sessionId);
    }
}
