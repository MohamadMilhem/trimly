package com.trimly.util;

import java.util.regex.Pattern;

/**
 * Input validation utility for user registration and login.
 * 
 * <p>CRITICAL: All validation methods enforce Latin-only characters (a-zA-Z0-9 and specific symbols).
 * Arabic characters (Unicode U+0600 to U+06FF) are explicitly rejected for username, email, and password fields.</p>
 * 
 * <p>Rationale: Database and authentication systems require ASCII-compatible identifiers.
 * UI labels and content CAN use Arabic, but credentials must be Latin-only.</p>
 */
public class InputValidator {
    
    // Regex patterns (compile once for performance)
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^[a-zA-Z0-9!@#$%^&*()_+=\\[\\]{}|;:'\",.<>/?`~-]{8,}$");
    private static final Pattern ARABIC_PATTERN = Pattern.compile("[\\u0600-\\u06FF]");
    
    /**
     * Validates username: 3-20 chars, alphanumeric + underscore only.
     * 
     * @param username Username to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidUsername(String username) {
        if (username == null || username.isEmpty()) {
            return false;
        }
        return USERNAME_PATTERN.matcher(username).matches() && !ARABIC_PATTERN.matcher(username).find();
    }
    
    /**
     * Validates email: standard email format, Latin only.
     * 
     * @param email Email to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches() && !ARABIC_PATTERN.matcher(email).find();
    }
    
    /**
     * Validates password: min 8 chars, Latin letters/numbers/symbols only.
     * 
     * @param password Password to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.isEmpty()) {
            return false;
        }
        return PASSWORD_PATTERN.matcher(password).matches() && !ARABIC_PATTERN.matcher(password).find();
    }
}
