package org.example.service.impl;

import java.time.Duration;
import org.example.model.Email;
import org.example.model.PasswordRecoveryToken;
import org.example.model.User;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.example.repository.RecoveryTokenRepository;
import org.example.service.AccountLookup;
import org.example.service.AccountMaintenance;
import org.example.service.PasswordRecoveryService;
import org.example.service.RecoveryMessage;

/** Lets a customer who forgot the password choose a new one through a single-use link. */
public class PasswordRecoveryServiceImpl implements PasswordRecoveryService {

    private static final Duration LINK_VALIDITY = Duration.ofMinutes(30);

    private final AccountLookup accounts;
    private final AccountMaintenance maintenance;
    private final RecoveryTokenRepository tokens;

    public PasswordRecoveryServiceImpl(AccountLookup accounts, AccountMaintenance maintenance,
                                       RecoveryTokenRepository tokens) {
        this.accounts = accounts;
        this.maintenance = maintenance;
        this.tokens = tokens;
    }

    /** Creates a recovery link for a registered e-mail or phone; unknown contacts get no link. */
    @Override
    public RecoveryMessage requestRecovery(String identifier) {
        User user = accounts.findByIdentifier(identifier)
                .orElseThrow(() -> new NotFoundException("این ایمیل یا شماره موبایل در فروشگاه ثبت نشده است."));
        PasswordRecoveryToken token = new PasswordRecoveryToken(user.getId(), LINK_VALIDITY);
        tokens.save(token);
        String destination = Email.looksLikeEmail(identifier)
                ? user.getEmail().orElseThrow().masked()
                : user.getPhone().orElseThrow().masked();
        return new RecoveryMessage(destination, token.getToken());
    }

    /** Opens the link and sets the new password; the link cannot be used twice. */
    @Override
    public void resetPassword(String tokenValue, String newRawPassword) {
        PasswordRecoveryToken token = tokens.findByToken(tokenValue == null ? "" : tokenValue.trim()).orElse(null);
        if (token == null || !token.isUsable()) {
            throw new ValidationException("لینک بازیابی نامعتبر است یا منقضی شده است.");
        }
        maintenance.changePassword(accounts.getById(token.getUserId()), newRawPassword);
        token.markUsed();
        tokens.save(token);
    }
}
