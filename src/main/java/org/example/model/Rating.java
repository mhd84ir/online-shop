package org.example.model;

import org.example.model.exception.ValidationException;

/** A score from 1 to 5 given to a product. */
public record Rating(int value) {

    public static final int MIN = 1;
    public static final int MAX = 5;

    public Rating {
        if (value < MIN || value > MAX) {
            throw new ValidationException("امتیاز باید بین ۱ تا ۵ باشد.");
        }
    }

    public static Rating of(int value) {
        return new Rating(value);
    }
}
