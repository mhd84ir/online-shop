package org.example.model;

import java.util.regex.Pattern;
import org.example.model.exception.ValidationException;

/** A ten-digit Iranian postal code. */
public record PostalCode(String value) {

    private static final Pattern FORMAT = Pattern.compile("^\\d{10}$");

    public PostalCode {
        value = Digits.withoutSeparators(value);
        if (!FORMAT.matcher(value).matches()) {
            throw new ValidationException("کد پستی باید ۱۰ رقم باشد.");
        }
    }

    public static PostalCode of(String raw) {
        return new PostalCode(raw);
    }
}
