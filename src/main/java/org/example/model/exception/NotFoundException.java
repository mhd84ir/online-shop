package org.example.model.exception;

/** A requested entity does not exist. */
public class NotFoundException extends DomainException {

    public NotFoundException(String message) {
        super(message);
    }
}
