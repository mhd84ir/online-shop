package org.example.model.exception;

/** Input data is empty, malformed or outside its allowed range. */
public class ValidationException extends DomainException {

    public ValidationException(String message) {
        super(message);
    }
}
