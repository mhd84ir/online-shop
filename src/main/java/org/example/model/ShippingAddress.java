package org.example.model;

/** Copy of an address taken when it is attached to an order, so later address edits do not change old orders. */
public record ShippingAddress(
        String recipientName,
        PhoneNumber phone,
        String country,
        String city,
        String addressLine,
        PostalCode postalCode,
        String title) {
}
