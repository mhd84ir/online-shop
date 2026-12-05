package org.example.service.impl;

import org.example.model.User;
import org.example.model.UserSession;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.AuthenticationRequiredException;
import org.example.model.exception.ValidationException;
import org.example.repository.SessionRepository;
import org.example.service.AccessGuard;
import org.example.service.AccountLookup;
import org.example.service.Authenticator;

/** Logs users in and out and decides whether a session may perform an operation. */
public class AuthServiceImpl implements Authenticator, AccessGuard {

    private final AccountLookup accounts;
    private final SessionRepository sessions;

    public AuthServiceImpl(AccountLookup accounts, SessionRepository sessions) {
        this.accounts = accounts;
        this.sessions = sessions;
    }

    @Override
    public UserSession login(String identifier, String rawPassword) {
        if (identifier == null || identifier.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            throw new ValidationException("ایمیل/شماره موبایل و رمز عبور نباید خالی باشند.");
        }
        User user = accounts.findByIdentifier(identifier)
                .filter(candidate -> accounts.isPasswordCorrect(candidate, rawPassword))
                .orElseThrow(() -> new AccessDeniedException("ایمیل/شماره موبایل یا رمز عبور اشتباه است."));
        if (!user.isActive()) {
            throw new AccessDeniedException("این حساب کاربری غیرفعال است.");
        }
        UserSession session = new UserSession(user.getId(), user.getRole());
        sessions.save(session);
        return session;
    }

    /** Ends the session; afterwards every operation that needs a login is refused. */
    @Override
    public void logout(UserSession session) {
        if (session == null) {
            return;
        }
        session.end();
        sessions.remove(session.getId());
    }

    @Override
    public User requireLoggedIn(UserSession session) {
        if (session == null || !session.isActive() || sessions.findById(session.getId()).isEmpty()) {
            throw new AuthenticationRequiredException("برای انجام این کار باید وارد حساب کاربری شوید.");
        }
        return accounts.getById(session.getUserId());
    }

    @Override
    public User requireCustomer(UserSession session) {
        User user = requireLoggedIn(session);
        if (!user.isCustomer()) {
            throw new AccessDeniedException("این بخش فقط برای مشتریان است.");
        }
        return user;
    }

    @Override
    public User requireManager(UserSession session) {
        User user = requireLoggedIn(session);
        if (!user.isManager()) {
            throw new AccessDeniedException("فقط مدیر فروشگاه مجاز به انجام این کار است.");
        }
        return user;
    }
}
