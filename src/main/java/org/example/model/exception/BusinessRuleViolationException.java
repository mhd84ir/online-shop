package org.example.model.exception;

/** The request is well-formed but breaks a domain rule (stock, state, ownership of an operation). */
public class BusinessRuleViolationException extends DomainException {

    public BusinessRuleViolationException(String message) {
        super(message);
    }
}
