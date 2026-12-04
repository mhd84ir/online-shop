package org.example.cli;

import java.util.List;
import java.util.OptionalInt;
import org.example.model.Address;
import org.example.service.AddressInput;
import org.example.service.AddressService;

/** Screens for the customer's delivery addresses. */
public class AddressCommands {

    private final ConsoleIO io;
    private final SessionState state;
    private final AddressService addressService;

    public AddressCommands(ConsoleIO io, SessionState state, AddressService addressService) {
        this.io = io;
        this.state = state;
        this.addressService = addressService;
    }

    public void showMenu() {
        while (true) {
            io.attempt(this::printAddresses);
            int choice = io.chooseOption("مدیریت آدرس‌ها",
                    List.of("افزودن آدرس", "ویرایش آدرس", "اصلاح کد پستی", "حذف آدرس", "انتخاب آدرس پیش‌فرض"), "بازگشت");
            switch (choice) {
                case 1 -> io.attempt(this::addAddress);
                case 2 -> io.attempt(this::editAddress);
                case 3 -> io.attempt(this::changePostalCode);
                case 4 -> io.attempt(this::deleteAddress);
                case 5 -> io.attempt(this::chooseDefault);
                default -> {
                    return;
                }
            }
        }
    }

    /** Adds an address and returns it, so a checkout in progress can use it at once. */
    public void addAddress() {
        io.title("افزودن آدرس");
        AddressInput input = new AddressInput(
                io.readLine("نام گیرنده"), io.readLine("شماره تلفن گیرنده"), io.readLine("کشور"), io.readLine("شهر"),
                io.readLine("آدرس"), io.readLine("کد پستی"), io.readLine("عنوان آدرس (مثلاً خانه)"));
        addressService.addAddress(state.get(), input);
        io.success("آدرس ذخیره شد.");
    }

    private void printAddresses() {
        List<Address> addresses = addressService.listAddresses(state.get());
        io.title("آدرس‌های من");
        if (addresses.isEmpty()) {
            io.println("هنوز آدرسی ثبت نکرده‌اید.");
            return;
        }
        for (int i = 0; i < addresses.size(); i++) {
            io.println((i + 1) + ". " + ViewFormatter.address(addresses.get(i)));
        }
    }

    private Address pick(String prompt) {
        List<Address> addresses = addressService.listAddresses(state.get());
        OptionalInt index = io.chooseIndex(prompt, addresses.size());
        return index.isPresent() ? addresses.get(index.getAsInt()) : null;
    }

    private void editAddress() {
        Address address = pick("شماره‌ی آدرس برای ویرایش");
        if (address == null) {
            return;
        }
        io.println("برای نگه داشتن مقدار فعلی، خالی بگذارید.");
        AddressInput input = new AddressInput(
                keep(io.readLine("نام گیرنده [" + address.getRecipientName() + "]"), address.getRecipientName()),
                keep(io.readLine("شماره تلفن [" + address.getPhone().value() + "]"), address.getPhone().value()),
                keep(io.readLine("کشور [" + address.getCountry() + "]"), address.getCountry()),
                keep(io.readLine("شهر [" + address.getCity() + "]"), address.getCity()),
                keep(io.readLine("آدرس [" + address.getAddressLine() + "]"), address.getAddressLine()),
                keep(io.readLine("کد پستی [" + address.getPostalCode().value() + "]"), address.getPostalCode().value()),
                keep(io.readLine("عنوان [" + address.getTitle() + "]"), address.getTitle()));
        addressService.updateAddress(state.get(), address.getId(), input);
        io.success("آدرس به‌روز شد.");
    }

    private void changePostalCode() {
        Address address = pick("شماره‌ی آدرس برای اصلاح کد پستی");
        if (address == null) {
            return;
        }
        addressService.changePostalCode(state.get(), address.getId(), io.readLine("کد پستی جدید"));
        io.success("کد پستی اصلاح شد.");
    }

    private void deleteAddress() {
        Address address = pick("شماره‌ی آدرس برای حذف");
        if (address == null) {
            return;
        }
        addressService.deleteAddress(state.get(), address.getId());
        io.success("آدرس حذف شد.");
    }

    private void chooseDefault() {
        Address address = pick("شماره‌ی آدرس پیش‌فرض");
        if (address == null) {
            return;
        }
        addressService.setDefaultAddress(state.get(), address.getId());
        io.success("آدرس پیش‌فرض تغییر کرد.");
    }

    private static String keep(String typed, String current) {
        return typed.isEmpty() ? current : typed;
    }
}
