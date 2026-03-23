package com.trimly.util;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for InputValidator class.
 * 
 * Tests verify that:
 * - Valid usernames, emails, and passwords are accepted
 * - Arabic characters are properly rejected in all fields
 * - Empty strings are properly rejected in all fields
 * - Input validation enforces Latin-only credentials for database compatibility
 */
public class InputValidatorTest {
    
    // ==================== VALID ACCEPTANCE TESTS ====================
    
    /**
     * Test: Valid username is accepted.
     * 
     * Verifies that a valid username (3-20 chars, alphanumeric + underscore)
     * is correctly accepted by the validation logic.
     * 
     * Approach:
     * 1. Create a valid username: "john_doe123"
     * 2. Call isValidUsername() with the test input
     * 3. Assert that validation returns true
     */
    @Test
    public void testValidUsernameAccepted() {
        String validUsername = "john_doe123";
        
        boolean result = InputValidator.isValidUsername(validUsername);
        
        assertTrue("Valid username 'john_doe123' should be accepted", result);
    }
    
    /**
     * Test: Valid email is accepted.
     * 
     * Verifies that a valid email (standard email format, no Arabic)
     * is correctly accepted by the validation logic.
     * 
     * Approach:
     * 1. Create a valid email: "user@example.com"
     * 2. Call isValidEmail() with the test input
     * 3. Assert that validation returns true
     */
    @Test
    public void testValidEmailAccepted() {
        String validEmail = "user@example.com";
        
        boolean result = InputValidator.isValidEmail(validEmail);
        
        assertTrue("Valid email 'user@example.com' should be accepted", result);
    }
    
    /**
     * Test: Valid password is accepted.
     * 
     * Verifies that a valid password (min 8 chars, Latin letters/numbers/symbols)
     * is correctly accepted by the validation logic.
     * 
     * Approach:
     * 1. Create a valid password: "SecurePass123!"
     * 2. Call isValidPassword() with the test input
     * 3. Assert that validation returns true
     */
    @Test
    public void testValidPasswordAccepted() {
        String validPassword = "SecurePass123!";
        
        boolean result = InputValidator.isValidPassword(validPassword);
        
        assertTrue("Valid password 'SecurePass123!' should be accepted", result);
    }
    
    // ==================== ARABIC CHARACTER REJECTION TESTS ====================
    
    /**
     * Test: Username with Arabic characters is rejected.
     * 
     * Verifies that usernames containing Arabic characters (even with valid
     * Latin prefix) are properly rejected for database compatibility.
     * Uses Unicode escape sequences for Arabic text.
     * 
     * Approach:
     * 1. Create a username with Arabic: "user\u0645\u062D\u0645\u062F" (user محمد)
     * 2. Call isValidUsername() with the test input
     * 3. Assert that validation returns false
     */
    @Test
    public void testUsernameWithArabicRejected() {
        // "user" + Arabic "محمد" (meem-haa-meem-dal)
        String usernameWithArabic = "user\u0645\u062D\u0645\u062F";
        
        boolean result = InputValidator.isValidUsername(usernameWithArabic);
        
        assertFalse("Username with Arabic characters should be rejected", result);
    }
    
    /**
     * Test: Email with Arabic characters is rejected.
     * 
     * Verifies that emails containing Arabic characters are properly rejected
     * for database compatibility, even in the local or domain part.
     * Uses Unicode escape sequences for Arabic text.
     * 
     * Approach:
     * 1. Create an email with Arabic: "user@\u0645\u062B\u0627\u0644.com" (user@مثال.com)
     * 2. Call isValidEmail() with the test input
     * 3. Assert that validation returns false
     */
    @Test
    public void testEmailWithArabicRejected() {
        // "user@" + Arabic "مثال" (meem-thaa-alif-lam) + ".com"
        String emailWithArabic = "user@\u0645\u062B\u0627\u0644.com";
        
        boolean result = InputValidator.isValidEmail(emailWithArabic);
        
        assertFalse("Email with Arabic characters should be rejected", result);
    }
    
    /**
     * Test: Password with Arabic characters is rejected.
     * 
     * Verifies that passwords containing Arabic characters are properly rejected
     * for database compatibility, even with valid Latin prefix/suffix.
     * Uses Unicode escape sequences for Arabic text.
     * 
     * Approach:
     * 1. Create a password with Arabic: "Pass\u0645\u062D\u0645\u062F123" (Pass محمد123)
     * 2. Call isValidPassword() with the test input
     * 3. Assert that validation returns false
     */
    @Test
    public void testPasswordWithArabicRejected() {
        // "Pass" + Arabic "محمد" (meem-haa-meem-dal) + "123"
        String passwordWithArabic = "Pass\u0645\u062D\u0645\u062F123";
        
        boolean result = InputValidator.isValidPassword(passwordWithArabic);
        
        assertFalse("Password with Arabic characters should be rejected", result);
    }
    
    // ==================== EMPTY STRING REJECTION TESTS ====================
    
    /**
     * Test: Empty username is rejected.
     * 
     * Verifies that an empty string is properly rejected as an invalid username.
     * This is critical for registration forms to prevent blank submissions.
     * 
     * Approach:
     * 1. Create an empty string: ""
     * 2. Call isValidUsername() with the test input
     * 3. Assert that validation returns false
     */
    @Test
    public void testEmptyUsernameRejected() {
        String emptyUsername = "";
        
        boolean result = InputValidator.isValidUsername(emptyUsername);
        
        assertFalse("Empty username should be rejected", result);
    }
    
    /**
     * Test: Empty email is rejected.
     * 
     * Verifies that an empty string is properly rejected as an invalid email.
     * This is critical for registration forms to prevent blank submissions.
     * 
     * Approach:
     * 1. Create an empty string: ""
     * 2. Call isValidEmail() with the test input
     * 3. Assert that validation returns false
     */
    @Test
    public void testEmptyEmailRejected() {
        String emptyEmail = "";
        
        boolean result = InputValidator.isValidEmail(emptyEmail);
        
        assertFalse("Empty email should be rejected", result);
    }
    
    /**
     * Test: Empty password is rejected.
     * 
     * Verifies that an empty string is properly rejected as an invalid password.
     * This is critical for registration forms to prevent blank submissions.
     * 
     * Approach:
     * 1. Create an empty string: ""
     * 2. Call isValidPassword() with the test input
     * 3. Assert that validation returns false
     */
    @Test
    public void testEmptyPasswordRejected() {
        String emptyPassword = "";
        
        boolean result = InputValidator.isValidPassword(emptyPassword);
        
        assertFalse("Empty password should be rejected", result);
    }
}
