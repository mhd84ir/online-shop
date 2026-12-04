package org.example.service.impl;

import java.util.List;
import org.example.model.Address;
import org.example.model.PhoneNumber;
import org.example.model.PostalCode;
import org.example.model.User;
import org.example.model.UserSession;
import org.example.repository.UserRepository;
import org.example.service.AccessGuard;
import org.example.service.AddressInput;
import org.example.service.AddressService;

/** Adds, edits, deletes and lists the delivery addresses of the logged-in customer. */
public class AddressServiceImpl implements AddressService {

    private final AccessGuard accessGuard;
    private final UserRepository users;

    public AddressServiceImpl(AccessGuard accessGuard, UserRepository users) {
        this.accessGuard = accessGuard;
        this.users = users;
    }

    @Override
    public Address addAddress(UserSession session, AddressInput input) {
        User customer = accessGuard.requireCustomer(session);
        Address address = new Address(input.recipientName(), PhoneNumber.of(input.phone()), input.country(),
                input.city(), input.addressLine(), PostalCode.of(input.postalCode()), input.title());
        customer.addAddress(address);
        users.save(customer);
        return address;
    }

    @Override
    public Address updateAddress(UserSession session, String addressId, AddressInput input) {
        User customer = accessGuard.requireCustomer(session);
        Address address = customer.findAddress(addressId);
        address.update(input.recipientName(), PhoneNumber.of(input.phone()), input.country(), input.city(),
                input.addressLine(), PostalCode.of(input.postalCode()), input.title());
        users.save(customer);
        return address;
    }

    @Override
    public Address changePostalCode(UserSession session, String addressId, String postalCode) {
        User customer = accessGuard.requireCustomer(session);
        Address address = customer.findAddress(addressId);
        address.changePostalCode(PostalCode.of(postalCode));
        users.save(customer);
        return address;
    }

    @Override
    public void deleteAddress(UserSession session, String addressId) {
        User customer = accessGuard.requireCustomer(session);
        customer.removeAddress(addressId);
        users.save(customer);
    }

    @Override
    public Address setDefaultAddress(UserSession session, String addressId) {
        User customer = accessGuard.requireCustomer(session);
        customer.setDefaultAddress(addressId);
        users.save(customer);
        return customer.findAddress(addressId);
    }

    @Override
    public List<Address> listAddresses(UserSession session) {
        return accessGuard.requireCustomer(session).getAddresses();
    }
}
