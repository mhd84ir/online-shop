package org.example.service;

import org.example.model.UserSession;

/** Logging users in and out. */
public interface Authenticator {

    UserSession login(String identifier, String rawPassword);

    /** Ends the session; afterwards every operation that needs a login is refused. */
    void logout(UserSession session);
}
