package org.example.cli;

import org.example.model.UserRole;
import org.example.model.UserSession;

/** Remembers who is logged in at this terminal. */
public class SessionState {

    private UserSession session;

    public UserSession get() {
        return session;
    }

    public void login(UserSession newSession) {
        this.session = newSession;
    }

    public void logout() {
        this.session = null;
    }

    public boolean isLoggedIn() {
        return session != null;
    }

    public boolean isManager() {
        return session != null && session.getRole() == UserRole.STORE_MANAGER;
    }
}
