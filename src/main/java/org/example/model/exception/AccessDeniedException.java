package org.example.model.exception;

/** The caller is logged in but is not allowed to perform the operation. */
public class AccessDeniedException extends DomainException {

    public AccessDeniedException(String message) {
        super(message);
    }
}
