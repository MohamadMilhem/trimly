package com.trimly.util;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;
import java.security.GeneralSecurityException;
import java.io.IOException;

/**
 * Session manager for secure user authentication persistence.
 * 
 * <p>Uses EncryptedSharedPreferences from androidx.security:security-crypto for secure storage
 * of user credentials and role. Session persists across app restarts.</p>
 * 
 * <p>NOTE: androidx.security:security-crypto:1.1.0-alpha06 is deprecated as of April 2025,
 * but still functional. Future migration to v2 recommended when stable.</p>
 */
public class SessionManager {
    
    private static final String PREFS_NAME = "trimly_session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_ROLE = "user_role";
    
    private static volatile SessionManager INSTANCE;
    private SharedPreferences sharedPreferences;
    
    private SessionManager(Context context) {
        try {
            MasterKey masterKey = new MasterKey.Builder(context.getApplicationContext())
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();
            
            sharedPreferences = EncryptedSharedPreferences.create(
                    context.getApplicationContext(),
                    PREFS_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (GeneralSecurityException | IOException e) {
            // Fallback: Use plain SharedPreferences if encryption fails
            // In production, you might want to force re-login instead
            sharedPreferences = context.getApplicationContext()
                    .getSharedPreferences(PREFS_NAME + "_plain", Context.MODE_PRIVATE);
        }
    }
    
    /**
     * Gets or creates the singleton instance of SessionManager.
     * 
     * @param context Application or Activity context
     * @return Singleton instance of SessionManager
     */
    public static SessionManager getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (SessionManager.class) {
                if (INSTANCE == null) {
                    INSTANCE = new SessionManager(context);
                }
            }
        }
        return INSTANCE;
    }
    
    /**
     * Saves user session with encrypted userId and role.
     * 
     * @param userId User ID from database
     * @param role User role ("CUSTOMER" or "BARBER_OWNER")
     */
    public void saveSession(long userId, String role) {
        sharedPreferences.edit()
                .putLong(KEY_USER_ID, userId)
                .putString(KEY_ROLE, role)
                .apply();
    }
    
    /**
     * Returns stored user ID.
     * 
     * @return User ID or -1 if not logged in
     */
    public long getUserId() {
        return sharedPreferences.getLong(KEY_USER_ID, -1L);
    }
    
    /**
     * Returns stored user role.
     * 
     * @return User role or null if not logged in
     */
    public String getRole() {
        return sharedPreferences.getString(KEY_ROLE, null);
    }
    
    /**
     * Checks if user is logged in.
     * 
     * @return true if session exists, false otherwise
     */
    public boolean isLoggedIn() {
        return getUserId() != -1L;
    }
    
    /**
     * Clears user session (logout).
     */
    public void clearSession() {
        sharedPreferences.edit().clear().apply();
    }
}
