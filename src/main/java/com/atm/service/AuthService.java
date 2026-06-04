package com.atm.service;

import com.atm.model.User;
import com.atm.storage.DataStore;
import com.atm.util.SecurityUtil;
import com.atm.util.SessionManager;
import com.atm.util.ValidationResult;

import java.time.LocalDateTime;

/**
 * Handles user authentication, lockout, and session management.
 */
public class AuthService {
    public static final int MAX_FAILED_ATTEMPTS = 3;
    public static final int LOCK_DURATION_MINUTES = 5;

    private final DataStore dataStore;
    private final SessionManager sessionManager;

    public AuthService(DataStore dataStore, SessionManager sessionManager) {
        this.dataStore = dataStore;
        this.sessionManager = sessionManager;
    }

    public ValidationResult login(String userId, char[] pin) {
        if (userId == null || userId.isBlank()) {
            return ValidationResult.error("Please enter your User ID.");
        }
        if (pin == null || pin.length == 0) {
            return ValidationResult.error("Please enter your PIN.");
        }

        var userOpt = dataStore.findUser(userId.trim());
        if (userOpt.isEmpty()) {
            return ValidationResult.error("Invalid User ID. Please try again.");
        }

        User user = userOpt.get();
        if (!user.isActive()) {
            return ValidationResult.error("This account has been deactivated. Contact your bank.");
        }

        if (user.isLocked()) {
            long minutes = java.time.Duration.between(LocalDateTime.now(), user.getLockedUntil()).toMinutes() + 1;
            return ValidationResult.error("Account locked due to failed attempts. Try again in " + minutes + " minute(s).");
        }

        String pinStr = new String(pin);
        if (SecurityUtil.verifyPin(pinStr, user.getPinHash())) {
            user.setFailedAttempts(0);
            user.setLockedUntil(null);
            dataStore.save();
            sessionManager.startSession(user);
            return ValidationResult.ok();
        }

        user.setFailedAttempts(user.getFailedAttempts() + 1);
        if (user.getFailedAttempts() >= MAX_FAILED_ATTEMPTS) {
            user.setLockedUntil(LocalDateTime.now().plusMinutes(LOCK_DURATION_MINUTES));
            dataStore.save();
            return ValidationResult.error("Too many failed attempts. Account locked for " + LOCK_DURATION_MINUTES + " minutes.");
        }

        int remaining = MAX_FAILED_ATTEMPTS - user.getFailedAttempts();
        dataStore.save();
        return ValidationResult.error("Incorrect PIN. " + remaining + " attempt(s) remaining.");
    }

    public void logout() {
        sessionManager.endSession();
    }

    public boolean requireActiveSession() {
        if (sessionManager.getCurrentUser() == null) {
            return false;
        }
        if (sessionManager.isExpired()) {
            sessionManager.endSession();
            return false;
        }
        sessionManager.touch();
        return true;
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }
}
