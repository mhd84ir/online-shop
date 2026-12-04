package org.example.service;

/** Lets a customer who forgot the password choose a new one through a single-use link. */
public interface PasswordRecoveryService {

    /** Creates a recovery link for a registered e-mail or phone; unknown contacts get no link. */
    RecoveryMessage requestRecovery(String identifier);

    /** Opens the link and sets the new password; the link cannot be used twice. */
    void resetPassword(String tokenValue, String newRawPassword);
}
