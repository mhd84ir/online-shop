package org.example.service;

import java.util.List;
import org.example.model.Address;
import org.example.model.PhoneNumber;
import org.example.model.PostalCode;
import org.example.model.User;
import org.example.model.UserSession;
import org.example.repository.UserRepository;

/** Adds, edits, deletes and lists the delivery addresses of the logged-in customer. */
public class AddressService {

    private final AuthService authService;
    private final UserRepository users;

    public AddressService(AuthService authService, UserRepository users) {
        this.authService = authService;
        this.users = users;
    }

    public Address addAddress(UserSession session, AddressInput input) {
        User customer = authService.requireCustomer(session);
        Address address = new Address(input.recipientName(), PhoneNumber.of(input.phone()), input.country(),
                input.city(), input.addressLine(), PostalCode.of(input.postalCode()), input.title());
        customer.addAddress(address);
        users.save(customer);
        return address;
    }

    public Address updateAddress(UserSession session, String addressId, AddressInput input) {
        User customer = authService.requireCustomer(session);
        Address address = customer.findAddress(addressId);
        address.update(input.recipientName(), PhoneNumber.of(input.phone()), input.country(), input.city(),
                input.addressLine(), PostalCode.of(input.postalCode()), input.title());
        users.save(customer);
        return address;
    }

    public Address changePostalCode(UserSession session, String addressId, String postalCode) {
        User customer = authService.requireCustomer(session);
        Address address = customer.findAddress(addressId);
        address.changePostalCode(PostalCode.of(postalCode));
        users.save(customer);
        return address;
    }

    public void deleteAddress(UserSession session, String addressId) {
        User customer = authService.requireCustomer(session);
        customer.removeAddress(addressId);
        users.save(customer);
    }

    public Address setDefaultAddress(UserSession session, String addressId) {
        User customer = authService.requireCustomer(session);
        customer.setDefaultAddress(addressId);
        users.save(customer);
        return customer.findAddress(addressId);
    }

    public List<Address> listAddresses(UserSession session) {
        return authService.requireCustomer(session).getAddresses();
    }
}
