package org.example.cli;

import org.example.model.UserSession;
import org.example.service.AccountRegistration;
import org.example.service.Authenticator;
import org.example.service.PasswordRecoveryService;
import org.example.service.RecoveryMessage;

/** Registration, login, logout and password recovery screens. */
public class AuthCommands {

    private final ConsoleIO io;
    private final SessionState state;
    private final AccountRegistration registration;
    private final Authenticator authenticator;
    private final PasswordRecoveryService recoveryService;

    public AuthCommands(ConsoleIO io, SessionState state, AccountRegistration registration,
                        Authenticator authenticator, PasswordRecoveryService recoveryService) {
        this.io = io;
        this.state = state;
        this.registration = registration;
        this.authenticator = authenticator;
        this.recoveryService = recoveryService;
    }

    public void register() {
        io.title("ثبت‌نام");
        String identifier = io.readLine("ایمیل یا شماره موبایل");
        String password = io.readLine("رمز عبور");
        io.attempt(() -> {
            registration.registerCustomer(identifier, password);
            io.success("ثبت‌نام با موفقیت انجام شد؛ اکنون می‌توانید وارد حساب خود شوید.");
        });
    }

    public void login() {
        io.title("ورود به حساب کاربری");
        String identifier = io.readLine("ایمیل یا شماره موبایل");
        String password = io.readLine("رمز عبور");
        io.attempt(() -> {
            UserSession session = authenticator.login(identifier, password);
            state.login(session);
            io.success("با موفقیت وارد شدید (" + ViewFormatter.role(session.getRole()) + ").");
        });
    }

    public void logout() {
        authenticator.logout(state.get());
        state.logout();
        io.success("از حساب کاربری خود خارج شدید.");
    }

    public void recoverPassword() {
        io.title("بازیابی رمز عبور");
        String identifier = io.readLine("ایمیل یا شماره موبایل ثبت‌شده");
        io.attempt(() -> {
            RecoveryMessage message = recoveryService.requestRecovery(identifier);
            io.success("لینک بازیابی رمز عبور به " + message.destination() + " ارسال شد.");
            io.println("(شبیه‌سازی ایمیل/پیامک) کد لینک بازیابی: " + message.token());
            String token = io.readLine("لینک را باز کنید: کد لینک را وارد کنید");
            String newPassword = io.readLine("رمز عبور جدید");
            recoveryService.resetPassword(token, newPassword);
            io.success("رمز عبور با موفقیت تغییر کرد؛ اکنون می‌توانید وارد حساب خود شوید.");
        });
    }
}
