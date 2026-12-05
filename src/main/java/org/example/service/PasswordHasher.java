package org.example.service;

/** Turns passwords into hashes and checks a password against a stored hash; the plain password is never stored. */
public interface PasswordHasher {

    String hash(String rawPassword);

    boolean matches(String rawPassword, String storedHash);
}
