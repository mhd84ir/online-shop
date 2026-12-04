package org.example.service.impl;

import java.util.Optional;
import org.example.model.Email;
import org.example.model.PhoneNumber;
import org.example.model.User;
import org.example.model.UserRole;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.example.repository.UserRepository;
import org.example.service.AccountLookup;
import org.example.service.AccountMaintenance;
import org.example.service.AccountRegistration;
import org.example.service.PasswordHasher;

/** Keeps the registered accounts and enforces the rules of registration and contact uniqueness. */
public class UserServiceImpl implements AccountRegistration, AccountLookup, AccountMaintenance {

    private static final int MIN_PASSWORD_LENGTH = 8;

    private final PasswordHasher passwordHasher;
    private final UserRepository users;

    public UserServiceImpl(PasswordHasher passwordHasher, UserRepository users) {
        this.passwordHasher = passwordHasher;
        this.users = users;
    }

    /** Registers a guest as a customer: format check, duplicate check, password hashing, account creation. */
    @Override
    public User registerCustomer(String identifier, String rawPassword) {
        return register(identifier, rawPassword, "", UserRole.CUSTOMER);
    }

    /** Creates a manager account. Managers are not self-registered; the application bootstrap creates them. */
    @Override
    public User registerManager(String identifier, String rawPassword, String fullName) {
        return register(identifier, rawPassword, fullName, UserRole.STORE_MANAGER);
    }

    @Override
    public User getById(String userId) {
        return users.findById(userId).orElseThrow(() -> new NotFoundException("کاربر مورد نظر وجود ندارد."));
    }

    /** Finds the account that uses the given e-mail or phone number; a malformed value matches nobody. */
    @Override
    public Optional<User> findByIdentifier(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return Optional.empty();
        }
        try {
            ContactPoint contact = ContactPoint.parse(identifier);
            return users.findAll().stream().filter(contact::isUsedBy).findFirst();
        } catch (ValidationException e) {
            return Optional.empty();
        }
    }

    @Override
    public boolean isPasswordCorrect(User user, String rawPassword) {
        return passwordHasher.matches(rawPassword, user.getPasswordHash());
    }

    /** Applies profile changes; a null argument keeps the current value, a blank one is rejected. */
    @Override
    public void updateProfile(User user, String fullName, String email, String phone) {
        String newFullName = fullName == null ? user.getFullName() : requireNotBlank(fullName);
        Email newEmail = email == null ? user.getEmail().orElse(null) : Email.of(requireNotBlank(email));
        PhoneNumber newPhone = phone == null ? user.getPhone().orElse(null) : PhoneNumber.of(requireNotBlank(phone));
        ensureNotUsedByAnotherUser(user, newEmail, newPhone);
        user.updateProfile(newFullName, newEmail, newPhone);
        users.save(user);
    }

    @Override
    public void changePassword(User user, String newRawPassword) {
        requireValidPassword(newRawPassword);
        user.changePasswordHash(passwordHasher.hash(newRawPassword));
        users.save(user);
    }

    private User register(String identifier, String rawPassword, String fullName, UserRole role) {
        ContactPoint contact = ContactPoint.parse(identifier);
        requireValidPassword(rawPassword);
        ensureNotUsedByAnotherUser(null, contact.email(), contact.phone());
        User user = new User(fullName, contact.email(), contact.phone(), passwordHasher.hash(rawPassword), role);
        users.save(user);
        return user;
    }

    private void ensureNotUsedByAnotherUser(User self, Email email, PhoneNumber phone) {
        for (User other : users.findAll()) {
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
