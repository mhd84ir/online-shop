package org.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;

/** A registered account: a customer or the store manager. */
public class User {

    private final String id;
    private String fullName;
    private Email email;
    private PhoneNumber phone;
    private String passwordHash;
    private final UserRole role;
    private boolean active;
    private final LocalDateTime createdAt;
    private final List<Address> addresses = new ArrayList<>();

    public User(String fullName, Email email, PhoneNumber phone, String passwordHash, UserRole role) {
        requireContact(email, phone);
        this.id = IdGenerator.newId();
        this.fullName = fullName == null ? "" : fullName.trim();
        this.email = email;
        this.phone = phone;
        this.passwordHash = Validation.requireText(passwordHash, "رمز عبور باید تعیین شود.");
        this.role = Validation.requireNonNull(role, "نقش کاربر باید مشخص باشد.");
        this.active = true;
        this.createdAt = LocalDateTime.now();
    }

    public void updateProfile(String newFullName, Email newEmail, PhoneNumber newPhone) {
        requireContact(newEmail, newPhone);
        this.fullName = newFullName == null ? "" : newFullName.trim();
        this.email = newEmail;
        this.phone = newPhone;
    }

    public void changePasswordHash(String newPasswordHash) {
        this.passwordHash = Validation.requireText(newPasswordHash, "رمز عبور باید تعیین شود.");
    }

    public void deactivate() {
        this.active = false;
    }

    public boolean isManager() {
        return role == UserRole.STORE_MANAGER;
    }

    public boolean isCustomer() {
        return role == UserRole.CUSTOMER;
    }

    public boolean usesEmail(Email candidate) {
        return email != null && email.equals(candidate);
    }

    public boolean usesPhone(PhoneNumber candidate) {
        return phone != null && phone.equals(candidate);
    }

    /** The first address becomes the default; adding a default address demotes the previous one. */
    public void addAddress(Address address) {
        if (addresses.isEmpty()) {
            address.setDefaultAddress(true);
        } else if (address.isDefaultAddress()) {
            clearDefaultFlag();
        }
        addresses.add(address);
    }

    public Address findAddress(String addressId) {
        return addresses.stream()
                .filter(address -> address.getId().equals(addressId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("این آدرس در فهرست آدرس‌های شما وجود ندارد."));
    }

    /** When the default address is removed, the first remaining address takes its place. */
    public void removeAddress(String addressId) {
        Address removed = findAddress(addressId);
        addresses.remove(removed);
        if (removed.isDefaultAddress() && !addresses.isEmpty()) {
            addresses.get(0).setDefaultAddress(true);
        }
    }

    public void setDefaultAddress(String addressId) {
        Address chosen = findAddress(addressId);
        clearDefaultFlag();
        chosen.setDefaultAddress(true);
    }

    public Optional<Address> getDefaultAddress() {
        return addresses.stream().filter(Address::isDefaultAddress).findFirst();
    }

    /** A name that is safe to show to other customers: personal details are partly hidden. */
    public String maskedDisplayName() {
        if (!fullName.isBlank()) {
            return fullName.charAt(0) + "***";
        }
        if (email != null) {
            return email.masked();
        }
        return phone.masked();
    }

    private void clearDefaultFlag() {
        addresses.forEach(address -> address.setDefaultAddress(false));
    }

    private static void requireContact(Email email, PhoneNumber phone) {
        if (email == null && phone == null) {
            throw new ValidationException("ایمیل یا شماره موبایل باید وارد شود.");
        }
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public Optional<Email> getEmail() {
        return Optional.ofNullable(email);
    }

    public Optional<PhoneNumber> getPhone() {
        return Optional.ofNullable(phone);
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<Address> getAddresses() {
        return Collections.unmodifiableList(addresses);
    }
}
