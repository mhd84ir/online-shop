package org.example.service;

import org.example.model.User;
import org.example.model.UserSession;

/** Decides whether a session may perform an operation; every protected use case asks it first. */
public interface AccessGuard {

    User requireLoggedIn(UserSession session);

    User requireCustomer(UserSession session);

    User requireManager(UserSession session);
}
