package com.trimly.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.trimly.data.Resource;
import com.trimly.data.local.entity.ProfileEntity;
import com.trimly.data.repository.UserRepository;
import com.trimly.util.AppExecutors;
import com.trimly.util.SessionManager;

/**
 * ViewModel for user profile operations.
 * 
 * <p>Extends AndroidViewModel to access Application context for initializing
 * UserRepository and SessionManager. Acts as a thin layer between the UI and
 * the Repository, delegating all business logic to the repository while managing
 * session state during logout.</p>
 * 
 * <p>Responsibilities:</p>
 * <ul>
 *   <li>Expose user profile via LiveData for reactive UI updates</li>
 *   <li>Update profile data (displayName, phone) via updateProfile()</li>
 *   <li>Logout user and clear session via logout()</li>
 * </ul>
 * 
 * <p>Thread safety:</p>
 * <ul>
 *   <li>UserRepository handles all blocking operations on background threads</li>
 *   <li>ViewModel doesn't perform any direct database operations</li>
 *   <li>SessionManager operations are IO (EncryptedSharedPreferences writes)</li>
 *   <li>LiveData automatically notifies observers on main thread of data changes</li>
 * </ul>
 */
public class ProfileViewModel extends AndroidViewModel {
    
    private final UserRepository userRepository;
    private final SessionManager sessionManager;
    private final AppExecutors executors;
    
    /**
     * Constructs ProfileViewModel with application context.
     * 
     * <p>Initializes UserRepository, SessionManager, and AppExecutors.
     * Uses application context to prevent memory leaks from activity references.</p>
     * 
     * @param application The application context
     */
    public ProfileViewModel(@NonNull Application application) {
        super(application);
        this.userRepository = new UserRepository(application);
        this.sessionManager = SessionManager.getInstance(application);
        this.executors = AppExecutors.getInstance();
    }
    
    /**
     * Returns user profile as LiveData.
     * 
     * <p>Fetches the profile for the currently logged-in user from UserRepository.
     * The userId is obtained from SessionManager to get the profile associated with
     * the logged-in session. LiveData automatically notifies observers when profile
     * data changes.</p>
     * 
     * @param userId The user ID to fetch profile for
     * @return LiveData of ProfileEntity for the user, or null if not found
     */
    public LiveData<ProfileEntity> getUserProfile(long userId) {
        return userRepository.getProfileByUserId(userId);
    }
    
    /**
     * Returns user by userId.
     * 
     * @param userId The user ID to fetch
     * @return LiveData of UserEntity
     */
    public LiveData<com.trimly.data.local.entity.UserEntity> getUserById(long userId) {
        return userRepository.getUserById(userId);
    }
    
    /**
     * Updates user profile with new data.
     * 
     * <p>Delegates to UserRepository.updateProfile() which executes the update
     * on AppExecutors.diskIO() background thread. Posts operation status to returned
     * LiveData for UI to observe loading/success/error states.</p>
     * 
     * <p>Execution flow:</p>
     * <ol>
     *   <li>Set LOADING state immediately on main thread</li>
     *   <li>Call userRepository.updateProfile(profile) on background thread</li>
     *   <li>Post SUCCESS or ERROR result to LiveData on main thread</li>
     * </ol>
     * 
     * @param profile The ProfileEntity with updated displayName, phone, etc.
     * @return LiveData wrapping Resource<Void> with operation status (LOADING, SUCCESS, ERROR)
     */
    public LiveData<Resource<Void>> updateProfile(ProfileEntity profile) {
        MediatorLiveData<Resource<Void>> result = new MediatorLiveData<>();
        result.setValue(Resource.loading(null));
        
        executors.diskIO().execute(() -> {
            try {
                LiveData<Resource<Void>> source = userRepository.updateProfile(profile);
                result.addSource(source, resource -> {
                    result.removeSource(source);
                    result.postValue(resource);
                });
            } catch (Exception e) {
                result.postValue(Resource.error("Failed to update profile: " + e.getMessage(), null));
            }
        });
        
        return result;
    }
    
    /**
     * Logs out the current user and clears session.
     * 
     * <p>Delegates to SessionManager.clearSession() which removes stored userId and role
     * from EncryptedSharedPreferences on background thread. After logout, SessionManager
     * .isLoggedIn() returns false.</p>
     * 
     * <p>Execution flow:</p>
     * <ol>
     *   <li>Set LOADING state immediately on main thread</li>
     *   <li>Call sessionManager.clearSession() on background thread (IO operation)</li>
     *   <li>Post SUCCESS result to LiveData on main thread</li>
     * </ol>
     * 
     * <p>The returned LiveData allows UI to trigger navigation (e.g., return to LoginFragment)
     * after receiving SUCCESS status.</p>
     * 
     * @return LiveData wrapping Resource<Void> with operation status (LOADING, SUCCESS, ERROR)
     */
    public LiveData<Resource<Void>> logout() {
        MediatorLiveData<Resource<Void>> result = new MediatorLiveData<>();
        result.setValue(Resource.loading(null));
        
        executors.diskIO().execute(() -> {
            try {
                sessionManager.clearSession();
                result.postValue(Resource.success(null));
            } catch (Exception e) {
                result.postValue(Resource.error("Logout failed: " + e.getMessage(), null));
            }
        });
        
        return result;
    }
}
