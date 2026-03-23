package com.trimly.util;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for PasswordUtil class.
 * 
 * Tests verify that:
 * - Password hashing and verification work correctly (roundtrip verification)
 * - Wrong passwords are correctly rejected during verification
 * - BCrypt cost factor 12 is properly applied to all hashes
 */
public class PasswordUtilTest {
    
    /**
     * Test: Hash and verify roundtrip.
     * 
     * Verifies that a password can be hashed and then verified successfully.
     * This is the happy path test for BCrypt hashing functionality.
     * 
     * Approach:
     * 1. Hash a plain-text password
     * 2. Verify the hashed password against the original plain-text
     * 3. Assert that verification returns true
     */
    @Test
    public void testHashAndVerifyRoundtrip() {
        String plainPassword = "testPassword123";
        
        // Hash the password
        String hashedPassword = PasswordUtil.hashPassword(plainPassword);
        
        // Verify the hash matches the original password
        boolean verified = PasswordUtil.verifyPassword(plainPassword, hashedPassword);
        
        assertTrue("Hashed password should verify against original password", verified);
    }
    
    /**
     * Test: Wrong password returns false.
     * 
     * Verifies that attempting to verify a password with the wrong plain-text
     * returns false. This ensures the verification function properly rejects mismatches.
     * 
     * Approach:
     * 1. Hash a correct password
     * 2. Try to verify with a different (wrong) password
     * 3. Assert that verification returns false
     */
    @Test
    public void testWrongPasswordReturnsFalse() {
        String correctPassword = "correctPassword123";
        String wrongPassword = "wrongPassword456";
        
        // Hash the correct password
        String hashedPassword = PasswordUtil.hashPassword(correctPassword);
        
        // Try to verify with the wrong password
        boolean verified = PasswordUtil.verifyPassword(wrongPassword, hashedPassword);
        
        assertFalse("Wrong password should not verify against the hash", verified);
    }
    
    /**
     * Test: Cost factor 12 is used.
     * 
     * Verifies that the BCrypt cost factor of 12 is applied when hashing.
     * BCrypt encodes the cost factor in the hash string format: $2a$12$...
     * where 12 is the cost factor (CPU iterations).
     * 
     * Approach:
     * 1. Hash a password
     * 2. Extract the BCrypt version and cost factor from the hash string
     * 3. Assert that hash starts with "$2a$12$" (BCrypt variant 2a with cost 12)
     */
    @Test
    public void testCostFactorIs12() {
        String plainPassword = "testPassword123";
        
        // Hash the password
        String hashedPassword = PasswordUtil.hashPassword(plainPassword);
        
        // BCrypt cost factor 12 is encoded as "$2a$12$" in the hash string
        assertTrue(
            "Hash should use BCrypt cost factor 12 (format: $2a$12$...)",
            hashedPassword.startsWith("$2a$12$")
        );
    }
}
