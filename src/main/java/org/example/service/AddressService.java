package org.example.service;

import java.util.List;
import org.example.model.Address;
import org.example.model.PhoneNumber;
import org.example.model.PostalCode;
import org.example.model.User;
import org.example.model.UserSession;

/** Adds, edits, deletes and lists the delivery addresses of the logged-in customer. */
public class AddressService {

    private final AuthService authService;

    public AddressService(AuthService authService) {
        this.authService = authService;
    }

    public Address addAddress(UserSession session, AddressInput input) {
        User customer = authService.requireCustomer(session);
        Address address = new Address(input.recipientName(), PhoneNumber.of(input.phone()), input.country(),
                input.city(), input.addressLine(), PostalCode.of(input.postalCode()), input.title());
        customer.addAddress(address);
        return address;
    }

    public Address updateAddress(UserSession session, String addressId, AddressInput input) {
        User customer = authService.requireCustomer(session);
        Address address = customer.findAddress(addressId);
        address.update(input.recipientName(), PhoneNumber.of(input.phone()), input.country(), input.city(),
                input.addressLine(), PostalCode.of(input.postalCode()), input.title());
        return address;
    }

    public Address changePostalCode(UserSession session, String addressId, String postalCode) {
        User customer = authService.requireCustomer(session);
        Address address = customer.findAddress(addressId);
        address.changePostalCode(PostalCode.of(postalCode));
        return address;
    }

    public void deleteAddress(UserSession session, String addressId) {
        authService.requireCustomer(session).removeAddress(addressId);
    }

    public Address setDefaultAddress(UserSession session, String addressId) {
        User customer = authService.requireCustomer(session);
        customer.setDefaultAddress(addressId);
        return customer.findAddress(addressId);
    }

    public List<Address> listAddresses(UserSession session) {
        return authService.requireCustomer(session).getAddresses();
    }
}
