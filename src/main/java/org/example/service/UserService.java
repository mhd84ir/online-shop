package org.example.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.example.model.Email;
import org.example.model.PhoneNumber;
import org.example.model.User;
import org.example.model.UserRole;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;

/** Keeps the registered accounts and enforces the rules of registration and contact uniqueness. */
public class UserService {

    private static final int MIN_PASSWORD_LENGTH = 8;

    private final Map<String, User> usersById = new LinkedHashMap<>();
    private final PasswordHasher passwordHasher;

    public UserService(PasswordHasher passwordHasher) {
        this.passwordHasher = passwordHasher;
    }

    /** Registers a guest as a customer: format check, duplicate check, password hashing, account creation. */
    public User registerCustomer(String identifier, String rawPassword) {
        return register(identifier, rawPassword, "", UserRole.CUSTOMER);
    }

    /** Creates a manager account. Managers are not self-registered; the application bootstrap creates them. */
    public User registerManager(String identifier, String rawPassword, String fullName) {
        return register(identifier, rawPassword, fullName, UserRole.STORE_MANAGER);
    }

    public User getById(String userId) {
        User user = usersById.get(userId);
        if (user == null) {
            throw new NotFoundException("کاربر مورد نظر وجود ندارد.");
        }
        return user;
    }

    /** Finds the account that uses the given e-mail or phone number; a malformed value matches nobody. */
    public Optional<User> findByIdentifier(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return Optional.empty();
        }
        try {
            ContactPoint contact = ContactPoint.parse(identifier);
            return usersById.values().stream().filter(contact::isUsedBy).findFirst();
        } catch (ValidationException e) {
            return Optional.empty();
        }
    }

    public boolean isPasswordCorrect(User user, String rawPassword) {
        return passwordHasher.matches(rawPassword, user.getPasswordHash());
    }

    /** Applies profile changes; a null argument keeps the current value, a blank one is rejected. */
    public void updateProfile(User user, String fullName, String email, String phone) {
        String newFullName = fullName == null ? user.getFullName() : requireNotBlank(fullName);
        Email newEmail = email == null ? user.getEmail().orElse(null) : Email.of(requireNotBlank(email));
        PhoneNumber newPhone = phone == null ? user.getPhone().orElse(null) : PhoneNumber.of(requireNotBlank(phone));
        ensureNotUsedByAnotherUser(user, newEmail, newPhone);
        user.updateProfile(newFullName, newEmail, newPhone);
    }

    public void changePassword(User user, String newRawPassword) {
        requireValidPassword(newRawPassword);
        user.changePasswordHash(passwordHasher.hash(newRawPassword));
    }

    private User register(String identifier, String rawPassword, String fullName, UserRole role) {
        ContactPoint contact = ContactPoint.parse(identifier);
        requireValidPassword(rawPassword);
        ensureNotUsedByAnotherUser(null, contact.email(), contact.phone());
        User user = new User(fullName, contact.email(), contact.phone(), passwordHasher.hash(rawPassword), role);
        usersById.put(user.getId(), user);
        return user;
    }

    private void ensureNotUsedByAnotherUser(User self, Email email, PhoneNumber phone) {
        for (User other : usersById.values()) {
            if (other == self) {
                continue;
            }
            if (email != null && other.usesEmail(email)) {
                throw new ValidationException("این ایمیل قبلاً ثبت شده است.");
            }
            if (phone != null && other.usesPhone(phone)) {
                throw new ValidationException("این شماره موبایل قبلاً ثبت شده است.");
            }
        }
    }

    private static void requireValidPassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new ValidationException("رمز عبور باید تعیین شود.");
        }
        if (rawPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("رمز عبور باید حداقل " + MIN_PASSWORD_LENGTH + " کاراکتر باشد.");
        }
    }

    private static String requireNotBlank(String value) {
        if (value.isBlank()) {
            throw new ValidationException("اطلاعات واردشده نباید خالی باشد.");
        }
        return value.trim();
    }
}
