package com.trimly.util;

import at.favre.lib.crypto.bcrypt.BCrypt;

/**
 * Utility class for password hashing and verification using BCrypt.
 * 
 * <p>CRITICAL: BCrypt operations are CPU-intensive and MUST be executed on a
 * background thread. Never call these methods from the main UI thread.</p>
 * 
 * <p>Use AppExecutors.diskIO() or repository/ViewModel background execution.</p>
 */
public class PasswordUtil {
    
    private static final int BCRYPT_COST = 12;
    
    /**
     * Hashes a plain-text password using BCrypt with cost factor 12.
     * 
     * <p>WARNING: CPU-intensive operation. Must run on background thread.</p>
     * 
     * @param plainPassword Plain-text password to hash
     * @return BCrypt hashed password string
     */
    public static String hashPassword(String plainPassword) {
        return BCrypt.withDefaults().hashToString(BCRYPT_COST, plainPassword.toCharArray());
    }
    
    /**
     * Verifies a plain-text password against a BCrypt hash.
     * 
     * <p>WARNING: CPU-intensive operation. Must run on background thread.</p>
     * 
     * @param plainPassword Plain-text password to verify
     * @param hashedPassword BCrypt hashed password to compare against
     * @return true if passwords match, false otherwise
     */
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        BCrypt.Result result = BCrypt.verifyer().verify(plainPassword.toCharArray(), hashedPassword);
        return result.verified;
    }
}
