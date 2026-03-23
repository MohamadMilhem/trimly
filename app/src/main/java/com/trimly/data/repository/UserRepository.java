package com.trimly.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.trimly.data.Resource;
import com.trimly.data.local.AppDatabase;
import com.trimly.data.local.dao.UserDao;
import com.trimly.data.local.dao.ProfileDao;
import com.trimly.data.local.entity.UserEntity;
import com.trimly.data.local.entity.ProfileEntity;
import com.trimly.util.AppExecutors;
import com.trimly.util.PasswordUtil;
import com.trimly.util.InputValidator;

/**
 * Repository for User authentication and registration operations.
 * 
 * <p>This class follows the MVVM Repository pattern as the single source of truth
 * for user-related data operations. All database and BCrypt operations are executed
 * on background threads using {@link AppExecutors#diskIO()}.</p>
 * 
 * <p>Key responsibilities:</p>
 * <ul>
 *   <li>User login with email/password verification (BCrypt comparison)</li>
 *   <li>User registration with input validation and atomic User+Profile creation</li>
 *   <li>Background thread execution for all blocking operations (BCrypt, Room queries)</li>
 *   <li>Resource wrapper pattern for status tracking (SUCCESS, ERROR, LOADING)</li>
 * </ul>
 * 
 * <p>Thread safety:</p>
 * <ul>
 *   <li>All BCrypt operations (hash/verify) run on diskIO() background thread</li>
 *   <li>All Room database queries/inserts run on diskIO() background thread</li>
 *   <li>LiveData updates use postValue() for thread-safe communication to main thread</li>
 * </ul>
 * 
 * @see AppExecutors
 * @see Resource
 * @see PasswordUtil
 * @see InputValidator
 */
public class UserRepository {
    
    private final UserDao userDao;
    private final ProfileDao profileDao;
    private final AppDatabase db;
    private final AppExecutors executors;
    
    /**
     * Constructs UserRepository with application context.
     * 
     * <p>Initializes database instance and executor pools. Uses application context
     * to prevent memory leaks from activity references.</p>
     * 
     * @param application The application context for database access
     */
    public UserRepository(Application application) {
        this.db = AppDatabase.getInstance(application);
        this.userDao = db.userDao();
        this.profileDao = db.profileDao();
        this.executors = AppExecutors.getInstance();
    }
    
    /**
     * Authenticates user with email and password.
     * 
     * <p>Execution flow:</p>
     * <ol>
     *   <li>Set loading state on main thread</li>
     *   <li>Query UserEntity by email on background thread (diskIO)</li>
     *   <li>If user not found, return error "User not found"</li>
     *   <li>If found, verify password with BCrypt on same background thread</li>
     *   <li>If password matches, return success with UserEntity</li>
     *   <li>If password mismatch, return error "Invalid password"</li>
     * </ol>
     * 
     * <p>All database and BCrypt operations run on {@link AppExecutors#diskIO()}
     * to avoid blocking the main UI thread (~100-200ms per BCrypt operation).</p>
     * 
     * @param email User's email address (not validated in this method - assumes UI validation)
     * @param password Plain text password to verify against stored BCrypt hash
     * @return LiveData wrapping Resource with UserEntity on success, or error message
     */
    public LiveData<Resource<UserEntity>> login(String email, String password) {
        MutableLiveData<Resource<UserEntity>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));
        
        executors.diskIO().execute(() -> {
            UserEntity user = userDao.getUserByEmail(email);
            if (user == null) {
                result.postValue(Resource.error("User not found", null));
                return;
            }
            
            // BCrypt verification is blocking (~100-200ms) - must run on background thread
            boolean passwordMatch = PasswordUtil.verifyPassword(password, user.getPasswordHash());
            if (passwordMatch) {
                result.postValue(Resource.success(user));
            } else {
                result.postValue(Resource.error("Invalid password", null));
            }
        });
        
        return result;
    }
    
     /**
      * Registers a new user with email, password, and role.
      * 
      * <p>Execution flow:</p>
      * <ol>
      *   <li>Validate email format with {@link InputValidator#isValidEmail(String)} on main thread</li>
      *   <li>Validate password format with {@link InputValidator#isValidPassword(String)} on main thread</li>
      *   <li>Check for duplicate email on background thread (diskIO)</li>
      *   <li>Hash password with BCrypt (cost factor 12) on background thread</li>
      *   <li>Insert User + empty Profile atomically in Room transaction</li>
      *   <li>Return success with generated userId</li>
      * </ol>
      * 
      * <p>Input validation rules:</p>
      * <ul>
      *   <li>Email: Standard email regex, rejects Arabic characters</li>
      *   <li>Password: Min 8 chars, Latin letters/numbers/symbols only</li>
      * </ul>
      * 
      * <p>Profile creation:</p>
      * <ul>
      *   <li>ProfileEntity initialized with userId foreign key</li>
      *   <li>displayName = empty string ""</li>
      *   <li>phone = null</li>
      *   <li>profileImageUri = null</li>
      * </ul>
      * 
      * <p>Transaction ensures atomic operation: if Profile insert fails, User insert
      * is rolled back automatically by Room.</p>
      * 
      * @param email User's email (must be valid format and unique)
      * @param password Plain text password (must meet validation rules)
      * @param role User role - "CUSTOMER" or "BARBER_OWNER"
      * @return LiveData wrapping Resource with generated userId on success, or error message
      */
     public LiveData<Resource<Long>> register(String email, String password, String role) {
         MutableLiveData<Resource<Long>> result = new MutableLiveData<>();
         result.setValue(Resource.loading(null));
         
         // Validate inputs on main thread (fast, no blocking)
         if (!InputValidator.isValidEmail(email)) {
             result.setValue(Resource.error("Invalid email format", null));
             return result;
         }
         if (!InputValidator.isValidPassword(password)) {
             result.setValue(Resource.error("Invalid password format", null));
             return result;
         }
         
         executors.diskIO().execute(() -> {
             // Check duplicate email
             UserEntity existingUser = userDao.getUserByEmail(email);
             if (existingUser != null) {
                 result.postValue(Resource.error("Email is already registered", null));
                 return;
             }
             
             // Hash password (blocking operation ~100-200ms)
             String hashedPassword = PasswordUtil.hashPassword(password);
             long timestamp = System.currentTimeMillis();
             
             // Atomic insert User + Profile in transaction
             final long[] userId = new long[1];
             db.runInTransaction(() -> {
                 UserEntity newUser = new UserEntity(0, email, hashedPassword, role, timestamp);
                 userId[0] = userDao.insert(newUser);
                 
                 ProfileEntity newProfile = new ProfileEntity(0, userId[0], "", null, null);
                 profileDao.insert(newProfile);
             });
             
             result.postValue(Resource.success(userId[0]));
         });
         
         return result;
     }
     
     /**
      * Retrieves user profile by userId.
      * 
      * <p>Returns a LiveData stream of the ProfileEntity for the specified user.
      * Room automatically executes the query on background thread and notifies observers
      * when the profile data changes.</p>
      * 
      * @param userId The user ID to fetch profile for
      * @return LiveData of ProfileEntity, or null if not found
      */
     public LiveData<ProfileEntity> getProfileByUserId(long userId) {
         return profileDao.getByUserId(userId);
     }
     
     /**
      * Retrieves user by userId.
      * 
      * @param userId The user ID to fetch
      * @return LiveData of UserEntity, or null if not found
      */
     public LiveData<UserEntity> getUserById(long userId) {
         return userDao.getById(userId);
     }
     
     /**
      * Updates an existing user profile.
      * 
      * <p>Execution flow:</p>
      * <ol>
      *   <li>Set loading state on main thread</li>
      *   <li>Call profileDao.update(profile) on background thread (diskIO)</li>
      *   <li>Return success or error via Resource wrapper</li>
      * </ol>
      * 
      * <p>Room update operations are blocking and must run on diskIO() background thread.</p>
      * 
      * @param profile The ProfileEntity with updated fields
      * @return LiveData wrapping Resource<Void> for operation status tracking
      */
     public LiveData<Resource<Void>> updateProfile(ProfileEntity profile) {
         MutableLiveData<Resource<Void>> result = new MutableLiveData<>();
         result.setValue(Resource.loading(null));
         
         executors.diskIO().execute(() -> {
             try {
                 profileDao.update(profile);
                 result.postValue(Resource.success(null));
             } catch (Exception e) {
                 result.postValue(Resource.error("Failed to update profile: " + e.getMessage(), null));
             }
         });
         
         return result;
     }
}
