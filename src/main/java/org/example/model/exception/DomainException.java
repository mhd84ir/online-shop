package org.example.model.exception;

/** Base type of every business-rule failure raised by the model and service layers. */
public class DomainException extends RuntimeException {

    public DomainException(String message) {
        super(message);
    }
}
