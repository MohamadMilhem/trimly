package com.trimly.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.trimly.data.Resource;
import com.trimly.data.repository.UserRepository;
import com.trimly.data.local.entity.UserEntity;
import com.trimly.util.SessionManager;

/**
 * ViewModel for authentication operations (login, register, logout).
 * 
 * <p>Extends AndroidViewModel to access Application context for initializing
 * UserRepository and SessionManager. Acts as a thin layer between the UI and
 * the Repository, delegating all business logic to the repository while managing
 * session state.</p>
 * 
 * <p>Responsibilities:</p>
 * <ul>
 *   <li>login(): Delegate to UserRepository and save session on success</li>
 *   <li>register(): Delegate to UserRepository without auto-login</li>
 *   <li>logout(): Clear session via SessionManager</li>
 * </ul>
 * 
 * <p>Thread safety:</p>
 * <ul>
 *   <li>UserRepository handles all blocking operations on background threads</li>
 *   <li>ViewModel doesn't perform any direct database or BCrypt operations</li>
 *   <li>Session management uses apply() for non-blocking SharedPreferences writes</li>
 * </ul>
 */
public class AuthViewModel extends AndroidViewModel {
    
    private final UserRepository userRepository;
    private final SessionManager sessionManager;
    
    /**
     * Constructs AuthViewModel with application context.
     * 
     * <p>Initializes UserRepository and SessionManager. Uses application context
     * to prevent memory leaks from activity references.</p>
     * 
     * @param application The application context
     */
    public AuthViewModel(Application application) {
        super(application);
        this.userRepository = new UserRepository(application);
        this.sessionManager = SessionManager.getInstance(application);
    }
    
    /**
     * Authenticates user with email and password.
     * 
     * <p>Delegates to UserRepository.login() which handles all authentication logic
     * on background threads. On successful login, saves the session with userId and
     * role to persist login state across app restarts.</p>
     * 
     * <p>Execution flow:</p>
     * <ol>
     *   <li>Call userRepository.login(email, password) to get LiveData</li>
     *   <li>Observe result to detect successful login</li>
     *   <li>Call sessionManager.saveSession(userId, role) on SUCCESS</li>
     *   <li>Return the original LiveData for UI to observe</li>
     * </ol>
     * 
     * @param email User's email address
     * @param password Plain text password to verify
     * @return LiveData wrapping Resource with UserEntity on success, or error message
     */
    public LiveData<Resource<UserEntity>> login(String email, String password) {
        LiveData<Resource<UserEntity>> result = userRepository.login(email, password);
        
        // Observe to save session on success
        result.observeForever(resource -> {
            if (resource.getStatus() == Resource.Status.SUCCESS && resource.getData() != null) {
                UserEntity user = resource.getData();
                sessionManager.saveSession(user.getId(), user.getRole());
            }
        });
        
        return result;
    }
    
    /**
     * Registers a new user with email, password, and role.
     * 
     * <p>Delegates to UserRepository.register() which handles input validation,
     * duplicate email checking, password hashing, and atomic User+Profile creation.
     * 
     * IMPORTANT: Does NOT auto-login after registration. This is a security best practice
     * to prevent account takeover if the registration endpoint is compromised. Users must
     * explicitly call login() after successful registration.</p>
     * 
     * @param email User's email (validated by repository)
     * @param password Plain text password (validated by repository)
     * @param role User role - "CUSTOMER" or "BARBER_OWNER"
     * @return LiveData wrapping Resource with generated userId on success, or error message
     */
    public LiveData<Resource<Long>> register(String email, String password, String role) {
        return userRepository.register(email, password, role);
    }
    
    /**
     * Clears user session (logout).
     * 
     * <p>Calls SessionManager.clearSession() to remove stored userId and role from
     * EncryptedSharedPreferences. After logout, isLoggedIn() returns false.</p>
     */
    public void logout() {
        sessionManager.clearSession();
    }
}
