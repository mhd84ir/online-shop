package org.example.model;

import java.util.regex.Pattern;
import org.example.model.exception.ValidationException;

/** An Iranian mobile number normalised to the form 09xxxxxxxxx. */
public record PhoneNumber(String value) {

    private static final Pattern MOBILE = Pattern.compile("^09\\d{9}$");

    public PhoneNumber {
        value = normalize(value);
        if (!MOBILE.matcher(value).matches()) {
            throw new ValidationException("شماره موبایل صحیح نیست (نمونه: 09123456789).");
        }
    }

    public static PhoneNumber of(String raw) {
        return new PhoneNumber(raw);
    }

    public String masked() {
        return value.substring(0, 4) + "***" + value.substring(value.length() - 3);
    }

    private static String normalize(String raw) {
        String digits = Digits.withoutSeparators(raw);
        if (digits.startsWith("+98")) {
            return "0" + digits.substring(3);
        }
        if (digits.startsWith("0098")) {
            return "0" + digits.substring(4);
        }
        if (digits.startsWith("98") && digits.length() == 12) {
            return "0" + digits.substring(2);
        }
        return digits;
    }
}
