package org.example.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

/** A single-use secret carried by the password recovery link. */
public class PasswordRecoveryToken {

    private final String token;
    private final String userId;
    private final LocalDateTime expiresAt;
    private boolean used;

    public PasswordRecoveryToken(String userId, Duration validity) {
        this.token = UUID.randomUUID().toString();
        this.userId = Validation.requireText(userId, "کاربر بازیابی مشخص نیست.");
        this.expiresAt = LocalDateTime.now().plus(validity);
    }

    public boolean isUsable() {
        return !used && LocalDateTime.now().isBefore(expiresAt);
    }

    public void markUsed() {
        this.used = true;
    }

    public String getToken() {
        return token;
    }

    public String getUserId() {
        return userId;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public boolean isUsed() {
        return used;
    }
}
