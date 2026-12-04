package org.example.model;

import java.time.LocalDateTime;

/** The period during which a user is logged in. */
public class UserSession {

    private final String id;
    private final String userId;
    private final UserRole role;
    private final LocalDateTime startedAt;
    private boolean active;

    public UserSession(String userId, UserRole role) {
        this.id = IdGenerator.newId();
        this.userId = Validation.requireText(userId, "کاربر نشست مشخص نیست.");
        this.role = Validation.requireNonNull(role, "نقش کاربر مشخص نیست.");
        this.startedAt = LocalDateTime.now();
        this.active = true;
    }

    public void end() {
        this.active = false;
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public UserRole getRole() {
        return role;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public boolean isActive() {
        return active;
    }
}
