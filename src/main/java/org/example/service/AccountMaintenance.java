package org.example.service;

import org.example.model.User;

/** Changing the data of an existing account. */
public interface AccountMaintenance {

    /** Applies profile changes; a null argument keeps the current value, a blank one is rejected. */
    void updateProfile(User user, String fullName, String email, String phone);

    void changePassword(User user, String newRawPassword);
}
