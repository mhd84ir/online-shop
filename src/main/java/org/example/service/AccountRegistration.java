package org.example.service;

import org.example.model.User;

/** Creating new accounts. */
public interface AccountRegistration {

    /** Registers a guest as a customer: format check, duplicate check, password hashing, account creation. */
    User registerCustomer(String identifier, String rawPassword);

    /** Creates a manager account. Managers are not self-registered; the application bootstrap creates them. */
    User registerManager(String identifier, String rawPassword, String fullName);
}
