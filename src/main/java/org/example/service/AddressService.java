package org.example.service;

import java.util.List;
import org.example.model.Address;
import org.example.model.UserSession;

/** Adds, edits, deletes and lists the delivery addresses of the logged-in customer. */
public interface AddressService {

    Address addAddress(UserSession session, AddressInput input);

    Address updateAddress(UserSession session, String addressId, AddressInput input);

    Address changePostalCode(UserSession session, String addressId, String postalCode);

    void deleteAddress(UserSession session, String addressId);

    Address setDefaultAddress(UserSession session, String addressId);

    List<Address> listAddresses(UserSession session);
}
