package com.atm.model;

import java.time.LocalDateTime;

/**
 * ATM user with credentials and security lock state.
 */
public class User {
    private String userId;
    private String pinHash;
    private String fullName;
    private String email;
    private int failedAttempts;
    private LocalDateTime lockedUntil;
    private boolean active;

    public User() {
        this.active = true;
        this.failedAttempts = 0;
    }

    public User(String userId, String pinHash, String fullName) {
        this();
        this.userId = userId;
        this.pinHash = pinHash;
        this.fullName = fullName;
    }

    public boolean isLocked() {
        if (lockedUntil == null) {
            return false;
        }
        if (LocalDateTime.now().isAfter(lockedUntil)) {
            lockedUntil = null;
            failedAttempts = 0;
            return false;
        }
        return true;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPinHash() {
        return pinHash;
    }

    public void setPinHash(String pinHash) {
        this.pinHash = pinHash;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public void setFailedAttempts(int failedAttempts) {
        this.failedAttempts = failedAttempts;
    }

    public LocalDateTime getLockedUntil() {
        return lockedUntil;
    }

    public void setLockedUntil(LocalDateTime lockedUntil) {
        this.lockedUntil = lockedUntil;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
