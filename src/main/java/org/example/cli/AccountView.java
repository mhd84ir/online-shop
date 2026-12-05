package org.example.cli;

import org.example.model.Address;
import org.example.model.User;

/** Text of a user profile and delivery addresses; the password never appears. */
public final class AccountView {

    private AccountView() {
    }

    /** The profile never includes the password or its hash. */
    public static String profile(User user) {
        return "نام: " + (user.getFullName().isBlank() ? "-" : user.getFullName()) + "\n"
                + "ایمیل: " + user.getEmail().map(email -> email.value()).orElse("-") + "\n"
                + "شماره موبایل: " + user.getPhone().map(phone -> phone.value()).orElse("-") + "\n"
                + "نقش: " + Labels.of(user.getRole()) + "\n"
                + "تاریخ عضویت: " + TextFormat.dateTime(user.getCreatedAt()) + "\n"
                + "رمز عبور: (هرگز نمایش داده نمی‌شود)";
    }

    public static String address(Address address) {
        return address.getTitle() + (address.isDefaultAddress() ? " (پیش‌فرض)" : "") + " | گیرنده: "
                + address.getRecipientName() + " | " + address.getPhone().value() + " | " + address.getCountry()
                + "، " + address.getCity() + "، " + address.getAddressLine() + " | کد پستی: "
                + address.getPostalCode().value();
    }
}
