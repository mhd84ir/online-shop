package org.example.service;

import org.example.model.User;
import org.example.model.UserSession;

/** Shows and edits the profile of the logged-in user. */
public interface ProfileService {

    /** Returns the user whose profile is shown; the password hash must never be displayed by callers. */
    User viewProfile(UserSession session);

    /** Null arguments keep the current value; empty or invalid values are rejected. */
    User updateProfile(UserSession session, String fullName, String email, String phone);
}
