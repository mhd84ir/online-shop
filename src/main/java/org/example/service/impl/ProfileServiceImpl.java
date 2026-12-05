package org.example.service.impl;

import org.example.model.User;
import org.example.model.UserSession;
import org.example.service.AccessGuard;
import org.example.service.AccountMaintenance;
import org.example.service.ProfileService;

/** Shows and edits the profile of the logged-in user. */
public class ProfileServiceImpl implements ProfileService {

    private final AccessGuard accessGuard;
    private final AccountMaintenance maintenance;

    public ProfileServiceImpl(AccessGuard accessGuard, AccountMaintenance maintenance) {
        this.accessGuard = accessGuard;
        this.maintenance = maintenance;
    }

    /** Returns the user whose profile is shown; the password hash must never be displayed by callers. */
    @Override
    public User viewProfile(UserSession session) {
        return accessGuard.requireLoggedIn(session);
    }

    /** Null arguments keep the current value; empty or invalid values are rejected. */
    @Override
    public User updateProfile(UserSession session, String fullName, String email, String phone) {
        User user = accessGuard.requireLoggedIn(session);
        maintenance.updateProfile(user, fullName, email, phone);
        return user;
    }
}
