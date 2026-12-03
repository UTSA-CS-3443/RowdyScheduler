package edu.utsa.rowdyscheduler.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * The parent class for everyone who can log in (Student and Admin).
 * It is "abstract", so you can never create a plain User - only a Student or an Admin.
 */
public abstract class User {

    // "private" = only this class can touch these fields directly (encapsulation).
    private final String userId;
    private final String username;
    private final String passwordHash;   // we never store the real password, only its hash
    private final String email;

    /**
     * Common constructor for every account type.
     * @param passwordHash SHA-256 hash of the password (never the password itself)
     */
    public User(String userId, String username, String passwordHash, String email) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
    }

    /** Hashes what the user typed and compares it to the stored hash. */
    public boolean checkPassword(String typedPassword) {
        return passwordHash.equals(hash(typedPassword));
    }

    /** Each subclass says what it is: "STUDENT" or "ADMIN" (polymorphism). */
    public abstract String getRole();

    /** Turns a plain password into a SHA-256 hash (64 hex characters). */
    public static String hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException("SHA-256 is not available", e);
        }
    }

    // Getters only - there are no setters, so login data can't be changed by accident.
    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getEmail() { return email; }
}
