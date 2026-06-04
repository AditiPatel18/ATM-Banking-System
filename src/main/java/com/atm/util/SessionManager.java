package com.atm.util;

import com.atm.model.User;

import java.time.LocalDateTime;

/**
 * Manages authenticated user session and timeout.
 */
public class SessionManager {
    public static final int SESSION_TIMEOUT_MINUTES = 5;

    private User currentUser;
    private LocalDateTime lastActivity;

    public void startSession(User user) {
        this.currentUser = user;
        touch();
    }

    public void touch() {
        this.lastActivity = LocalDateTime.now();
    }

    public void endSession() {
        this.currentUser = null;
        this.lastActivity = null;
    }

    public boolean isSessionActive() {
        if (currentUser == null || lastActivity == null) {
            return false;
        }
        return LocalDateTime.now().isBefore(lastActivity.plusMinutes(SESSION_TIMEOUT_MINUTES));
    }

    public boolean isExpired() {
        return currentUser != null && !isSessionActive();
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public int getRemainingSeconds() {
        if (lastActivity == null) {
            return 0;
        }
        LocalDateTime expiry = lastActivity.plusMinutes(SESSION_TIMEOUT_MINUTES);
        long seconds = java.time.Duration.between(LocalDateTime.now(), expiry).getSeconds();
        return (int) Math.max(0, seconds);
    }
}
