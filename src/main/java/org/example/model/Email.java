package org.example.model;

import java.util.Locale;
import java.util.regex.Pattern;
import org.example.model.exception.ValidationException;

/** A syntactically valid e-mail address, stored in lower case. */
public record Email(String value) {

    private static final Pattern FORMAT =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");

    public Email {
        value = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
        if (!FORMAT.matcher(value).matches()) {
            throw new ValidationException("فرمت ایمیل صحیح نیست.");
        }
    }

    public static Email of(String raw) {
        return new Email(raw);
    }

    /** Login and registration accept "email or phone"; the presence of '@' tells which one was typed. */
    public static boolean looksLikeEmail(String raw) {
        return raw != null && raw.contains("@");
    }

    public String masked() {
        int atIndex = value.indexOf('@');
        return value.charAt(0) + "***" + value.substring(atIndex);
    }
}
