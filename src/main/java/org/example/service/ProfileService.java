package org.example.service;

import org.example.model.User;
import org.example.model.UserSession;

/** Shows and edits the profile of the logged-in user. */
public class ProfileService {

    private final AuthService authService;
    private final UserService userService;

    public ProfileService(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    /** Returns the user whose profile is shown; the password hash must never be displayed by callers. */
    public User viewProfile(UserSession session) {
        return authService.requireLoggedIn(session);
    }

    /** Null arguments keep the current value; empty or invalid values are rejected. */
    public User updateProfile(UserSession session, String fullName, String email, String phone) {
        User user = authService.requireLoggedIn(session);
        userService.updateProfile(user, fullName, email, phone);
        return user;
    }
}
