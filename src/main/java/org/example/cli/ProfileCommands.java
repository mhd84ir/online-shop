package org.example.cli;

import java.util.List;
import org.example.model.User;
import org.example.service.ProfileService;

/** Profile screens: view, edit and the entrance to address management. */
public class ProfileCommands {

    private final ConsoleIO io;
    private final SessionState state;
    private final ProfileService profileService;
    private final AddressCommands addressCommands;

    public ProfileCommands(ConsoleIO io, SessionState state, ProfileService profileService,
                           AddressCommands addressCommands) {
        this.io = io;
        this.state = state;
        this.profileService = profileService;
        this.addressCommands = addressCommands;
    }

    public void showMenu() {
        while (true) {
            int choice = io.chooseOption("پروفایل کاربری",
                    List.of("مشاهده پروفایل", "ویرایش پروفایل", "مدیریت آدرس‌ها"), "بازگشت");
            switch (choice) {
                case 1 -> io.attempt(this::viewProfile);
                case 2 -> io.attempt(this::editProfile);
                case 3 -> addressCommands.showMenu();
                default -> {
                    return;
                }
            }
        }
    }

    private void viewProfile() {
        io.title("اطلاعات پروفایل");
        io.println(ViewFormatter.profile(profileService.viewProfile(state.get())));
    }

    private void editProfile() {
        User user = profileService.viewProfile(state.get());
        io.println("برای نگه داشتن مقدار فعلی، خالی بگذارید.");
        String fullName = io.readLine("نام [" + user.getFullName() + "]");
        String email = io.readLine("ایمیل [" + user.getEmail().map(value -> value.value()).orElse("-") + "]");
        String phone = io.readLine("شماره موبایل [" + user.getPhone().map(value -> value.value()).orElse("-") + "]");
        User updated = profileService.updateProfile(state.get(),
                fullName.isEmpty() ? null : fullName, email.isEmpty() ? null : email, phone.isEmpty() ? null : phone);
        io.success("پروفایل به‌روز شد.");
        io.println(ViewFormatter.profile(updated));
    }
}
