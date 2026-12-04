package org.example.service;

/** Raw address fields typed by the customer, before validation. */
public record AddressInput(
        String recipientName,
        String phone,
        String country,
        String city,
        String addressLine,
        String postalCode,
        String title) {
}
