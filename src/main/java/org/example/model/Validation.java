package org.example.model;

import org.example.model.exception.ValidationException;

/** Shared argument checks used by the entities of the model layer. */
final class Validation {

    private Validation() {
    }

    static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(message);
        }
        return value.trim();
    }

    static <T> T requireNonNull(T value, String message) {
        if (value == null) {
            throw new ValidationException(message);
        }
        return value;
    }
}
