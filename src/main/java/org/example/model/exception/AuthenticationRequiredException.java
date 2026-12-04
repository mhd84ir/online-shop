package org.example.model.exception;

/** The operation needs a logged-in user (guests are rejected). */
public class AuthenticationRequiredException extends DomainException {

    public AuthenticationRequiredException(String message) {
        super(message);
    }
}
