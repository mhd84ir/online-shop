package org.example.model;

/** A delivery address owned by a user. */
public class Address {

    private final String id;
    private String recipientName;
    private PhoneNumber phone;
    private String country;
    private String city;
    private String addressLine;
    private PostalCode postalCode;
    private String title;
    private boolean defaultAddress;

    public Address(String recipientName, PhoneNumber phone, String country, String city,
                   String addressLine, PostalCode postalCode, String title) {
        this.id = IdGenerator.newId();
        applyDetails(recipientName, phone, country, city, addressLine, postalCode, title);
    }

    /** Replaces all details; nothing is changed when any detail is invalid. */
    public void update(String recipientName, PhoneNumber phone, String country, String city,
                       String addressLine, PostalCode postalCode, String title) {
        applyDetails(recipientName, phone, country, city, addressLine, postalCode, title);
    }

    private void applyDetails(String recipientName, PhoneNumber phone, String country, String city,
                              String addressLine, PostalCode postalCode, String title) {
        String checkedRecipient = Validation.requireText(recipientName, "نام گیرنده نباید خالی باشد.");
        PhoneNumber checkedPhone = Validation.requireNonNull(phone, "شماره تلفن گیرنده باید وارد شود.");
        String checkedCountry = Validation.requireText(country, "کشور نباید خالی باشد.");
        String checkedCity = Validation.requireText(city, "شهر نباید خالی باشد.");
        String checkedLine = Validation.requireText(addressLine, "نشانی نباید خالی باشد.");
        PostalCode checkedPostalCode = Validation.requireNonNull(postalCode, "کد پستی باید وارد شود.");
        String checkedTitle = Validation.requireText(title, "عنوان آدرس نباید خالی باشد.");
        this.recipientName = checkedRecipient;
        this.phone = checkedPhone;
        this.country = checkedCountry;
        this.city = checkedCity;
        this.addressLine = checkedLine;
        this.postalCode = checkedPostalCode;
        this.title = checkedTitle;
    }

    public void changePostalCode(PostalCode newPostalCode) {
        this.postalCode = Validation.requireNonNull(newPostalCode, "کد پستی باید وارد شود.");
    }

    /** The default flag is controlled by the owning {@link User} so that only one address is default. */
    void setDefaultAddress(boolean defaultAddress) {
        this.defaultAddress = defaultAddress;
    }

    public ShippingAddress toShippingAddress() {
        return new ShippingAddress(recipientName, phone, country, city, addressLine, postalCode, title);
    }

    public String getId() {
        return id;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public PhoneNumber getPhone() {
        return phone;
    }

    public String getCountry() {
        return country;
    }

    public String getCity() {
        return city;
    }

    public String getAddressLine() {
        return addressLine;
    }

    public PostalCode getPostalCode() {
        return postalCode;
    }

    public String getTitle() {
        return title;
    }

    public boolean isDefaultAddress() {
        return defaultAddress;
    }
}
