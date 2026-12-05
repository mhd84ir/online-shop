package org.example.service.impl;

import org.example.model.Email;
import org.example.model.PhoneNumber;
import org.example.model.User;
import org.example.model.exception.ValidationException;

/** What the user typed in the "email or phone" field, already validated: exactly one of the two is set. */
record ContactPoint(Email email, PhoneNumber phone) {

    static ContactPoint parse(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException("ایمیل یا شماره موبایل باید وارد شود.");
        }
        if (Email.looksLikeEmail(raw)) {
            return new ContactPoint(Email.of(raw), null);
        }
        return new ContactPoint(null, PhoneNumber.of(raw));
    }

    boolean isUsedBy(User user) {
        return (email != null && user.usesEmail(email)) || (phone != null && user.usesPhone(phone));
    }
}
