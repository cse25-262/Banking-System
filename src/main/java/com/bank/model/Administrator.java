package com.bank.model;

import com.bank.util.PasswordHasher;

public final class Administrator {
    private final String username;
    private final String passwordHash;

    private Administrator(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public static Administrator create(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Administrator username and password are required.");
        }
        return new Administrator(username.trim(), PasswordHasher.createHash(password));
    }

    public static Administrator fromStored(String username, String passwordHash) {
        return new Administrator(username, passwordHash);
    }

    public String getUsername() { return username; }
    public String passwordHashForPersistence() { return passwordHash; }
    public boolean checkPassword(String attempt) { return PasswordHasher.matches(passwordHash, attempt); }
}
