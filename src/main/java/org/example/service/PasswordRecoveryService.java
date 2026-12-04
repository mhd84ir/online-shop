package org.example.service;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import org.example.model.Email;
import org.example.model.PasswordRecoveryToken;
import org.example.model.User;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;

/** Lets a customer who forgot the password choose a new one through a single-use link. */
public class PasswordRecoveryService {

    private static final Duration LINK_VALIDITY = Duration.ofMinutes(30);

    private final UserService userService;
    private final Map<String, PasswordRecoveryToken> tokens = new HashMap<>();

    public PasswordRecoveryService(UserService userService) {
        this.userService = userService;
    }

    /** Creates a recovery link for a registered e-mail or phone; unknown contacts get no link. */
    public RecoveryMessage requestRecovery(String identifier) {
        User user = userService.findByIdentifier(identifier)
                .orElseThrow(() -> new NotFoundException("این ایمیل یا شماره موبایل در فروشگاه ثبت نشده است."));
        PasswordRecoveryToken token = new PasswordRecoveryToken(user.getId(), LINK_VALIDITY);
        tokens.put(token.getToken(), token);
        String destination = Email.looksLikeEmail(identifier)
                ? user.getEmail().orElseThrow().masked()
                : user.getPhone().orElseThrow().masked();
        return new RecoveryMessage(destination, token.getToken());
    }

    /** Opens the link and sets the new password; the link cannot be used twice. */
    public void resetPassword(String tokenValue, String newRawPassword) {
        PasswordRecoveryToken token = tokens.get(tokenValue == null ? "" : tokenValue.trim());
        if (token == null || !token.isUsable()) {
            throw new ValidationException("لینک بازیابی نامعتبر است یا منقضی شده است.");
        }
        userService.changePassword(userService.getById(token.getUserId()), newRawPassword);
        token.markUsed();
    }
}
