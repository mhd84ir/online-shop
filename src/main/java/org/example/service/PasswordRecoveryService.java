package org.example.service;

import java.time.Duration;
import org.example.model.Email;
import org.example.model.PasswordRecoveryToken;
import org.example.model.User;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.example.repository.RecoveryTokenRepository;

/** Lets a customer who forgot the password choose a new one through a single-use link. */
public class PasswordRecoveryService {

    private static final Duration LINK_VALIDITY = Duration.ofMinutes(30);

    private final UserService userService;
    private final RecoveryTokenRepository tokens;

    public PasswordRecoveryService(UserService userService, RecoveryTokenRepository tokens) {
        this.userService = userService;
        this.tokens = tokens;
    }

    /** Creates a recovery link for a registered e-mail or phone; unknown contacts get no link. */
    public RecoveryMessage requestRecovery(String identifier) {
        User user = userService.findByIdentifier(identifier)
                .orElseThrow(() -> new NotFoundException("این ایمیل یا شماره موبایل در فروشگاه ثبت نشده است."));
        PasswordRecoveryToken token = new PasswordRecoveryToken(user.getId(), LINK_VALIDITY);
        tokens.save(token);
        String destination = Email.looksLikeEmail(identifier)
                ? user.getEmail().orElseThrow().masked()
                : user.getPhone().orElseThrow().masked();
        return new RecoveryMessage(destination, token.getToken());
    }

    /** Opens the link and sets the new password; the link cannot be used twice. */
    public void resetPassword(String tokenValue, String newRawPassword) {
        PasswordRecoveryToken token = tokens.findByToken(tokenValue == null ? "" : tokenValue.trim()).orElse(null);
        if (token == null || !token.isUsable()) {
            throw new ValidationException("لینک بازیابی نامعتبر است یا منقضی شده است.");
        }
        userService.changePassword(userService.getById(token.getUserId()), newRawPassword);
        token.markUsed();
        tokens.save(token);
    }
}
