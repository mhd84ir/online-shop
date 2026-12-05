package org.example;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.example.cli.ViewFormatter;
import org.example.model.Address;
import org.example.model.User;
import org.example.model.UserSession;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.AuthenticationRequiredException;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.example.service.AddressInput;
import org.example.service.RecoveryMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** User stories US-01 to US-07: registration, login, recovery, profile and addresses. */
class AccountRulesTest {

    private ShopFixture shop;

    @BeforeEach
    void setUp() {
        shop = new ShopFixture();
    }

    @Test
    void registrationCreatesAccountAndStoresOnlyAHash() {
        User ali = shop.registration.registerCustomer("ali@example.com", "Secret123");

        assertTrue(shop.accounts.findByIdentifier("ali@example.com").isPresent());
        assertFalse(ali.getPasswordHash().contains("Secret123"));
        assertTrue(shop.hasher.matches("Secret123", ali.getPasswordHash()));
    }

    @Test
    void registrationRejectsMalformedOrMissingData() {
        assertThrows(ValidationException.class, () -> shop.registration.registerCustomer("ali@@x", "Secret123"));
        assertThrows(ValidationException.class, () -> shop.registration.registerCustomer("", "Secret123"));
        assertThrows(ValidationException.class, () -> shop.registration.registerCustomer("n@x.com", ""));
    }

    @Test
    void registrationRejectsDuplicateEmailAndPhone() {
        shop.registration.registerCustomer("ali@example.com", "Secret123");
        shop.registration.registerCustomer("09123456780", "Secret123");

        assertThrows(ValidationException.class, () -> shop.registration.registerCustomer("ALI@example.com", "Secret123"));
        assertThrows(ValidationException.class, () -> shop.registration.registerCustomer("+989123456780", "Secret123"));
    }

    @Test
    void phoneNumbersAreNormalised() {
        User sara = shop.registration.registerCustomer("۰۹۱۲۳۴۵۶۷۸۰", "Secret123");

        assertEquals("09123456780", sara.getPhone().orElseThrow().value());
    }

    @Test
    void loginNeedsCorrectNonEmptyCredentials() {
        shop.registration.registerCustomer("ali@example.com", "Secret123");

        assertThrows(ValidationException.class, () -> shop.auth.login("", ""));
        assertThrows(AccessDeniedException.class, () -> shop.auth.login("ali@example.com", "wrongwrong"));
        assertNotNull(shop.auth.login("ali@example.com", "Secret123"));
    }

    @Test
    void afterLogoutTheSessionCannotReachUserAreas() {
        UserSession session = shop.customer("ali@example.com");

        shop.auth.logout(session);

        assertThrows(AuthenticationRequiredException.class, () -> shop.carts.viewCart(session));
        assertThrows(AuthenticationRequiredException.class, () -> shop.carts.viewCart(null));
    }

    @Test
    void passwordRecoveryWorksOnceForRegisteredContactsOnly() {
        shop.registration.registerCustomer("ali@example.com", "Secret123");

        assertThrows(NotFoundException.class, () -> shop.recovery.requestRecovery("nobody@example.com"));
        RecoveryMessage message = shop.recovery.requestRecovery("ali@example.com");
        assertFalse(message.destination().contains("ali@"));

        shop.recovery.resetPassword(message.token(), "NewSecret123");

        assertNotNull(shop.auth.login("ali@example.com", "NewSecret123"));
        assertThrows(ValidationException.class, () -> shop.recovery.resetPassword(message.token(), "Another12345"));
    }

    @Test
    void recoveryRejectsAWeakNewPassword() {
        shop.registration.registerCustomer("ali@example.com", "Secret123");
        String token = shop.recovery.requestRecovery("ali@example.com").token();

        assertThrows(ValidationException.class, () -> shop.recovery.resetPassword(token, "123"));
    }

    @Test
    void profileViewNeverShowsThePassword() {
        UserSession session = shop.customer("ali@example.com");
        User user = shop.profile.viewProfile(session);

        String shown = ViewFormatter.profile(user);

        assertFalse(shown.contains(user.getPasswordHash()));
        assertFalse(shown.contains(ShopFixture.CUSTOMER_PASSWORD));
    }

    @Test
    void profileUpdateRejectsEmptyInvalidAndForeignValues() {
        UserSession ali = shop.customer("ali@example.com");
        shop.customer("09123456780");

        shop.profile.updateProfile(ali, null, null, "09121112233");

        assertEquals("09121112233", shop.profile.viewProfile(ali).getPhone().orElseThrow().value());
        assertThrows(ValidationException.class, () -> shop.profile.updateProfile(ali, null, null, "   "));
        assertThrows(ValidationException.class, () -> shop.profile.updateProfile(ali, null, null, "123"));
        assertThrows(ValidationException.class, () -> shop.profile.updateProfile(ali, null, null, "09123456780"));
    }

    @Test
    void addressesCanBeAddedEditedDefaultedAndDeleted() {
        UserSession ali = shop.customer("ali@example.com");
        Address home = shop.addresses.addAddress(ali, ShopFixture.validAddress());
        Address work = shop.addresses.addAddress(ali,
                new AddressInput("Ali", "09121112233", "ایران", "تهران", "آزادی", "0987654321", "محل کار"));

        assertTrue(home.isDefaultAddress());
        assertFalse(work.isDefaultAddress());

        shop.addresses.setDefaultAddress(ali, work.getId());
        assertTrue(work.isDefaultAddress());
        assertFalse(home.isDefaultAddress());

        shop.addresses.changePostalCode(ali, home.getId(), "1111111111");
        assertEquals("1111111111", home.getPostalCode().value());

        shop.addresses.deleteAddress(ali, work.getId());
        assertEquals(1, shop.addresses.listAddresses(ali).size());
        assertTrue(home.isDefaultAddress());
    }

    @Test
    void addressDataMustBeValid() {
        UserSession ali = shop.customerWithAddress("ali@example.com");
        Address home = shop.firstAddress(ali);

        assertThrows(ValidationException.class, () -> shop.addresses.changePostalCode(ali, home.getId(), "12"));
        assertThrows(ValidationException.class, () -> shop.addresses.addAddress(ali,
                new AddressInput("A", "1", "ایران", "تهران", "x", "1234567890", "t")));
        assertThrows(ValidationException.class, () -> shop.addresses.addAddress(ali,
                new AddressInput("A", "09121112233", "ایران", "", "x", "1234567890", "t")));
    }

    @Test
    void aCustomerCannotTouchAnotherCustomersAddress() {
        UserSession ali = shop.customerWithAddress("ali@example.com");
        UserSession sara = shop.customer("09123456780");
        Address home = shop.firstAddress(ali);

        assertThrows(NotFoundException.class, () -> shop.addresses.deleteAddress(sara, home.getId()));
        assertDoesNotThrow(() -> shop.addresses.listAddresses(sara));
    }
}
