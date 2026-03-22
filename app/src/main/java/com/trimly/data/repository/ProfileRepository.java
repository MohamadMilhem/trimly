package com.trimly.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;

import com.trimly.data.local.AppDatabase;
import com.trimly.data.local.dao.ProfileDao;
import com.trimly.data.local.entity.ProfileEntity;
import com.trimly.util.AppExecutors;

/**
 * Repository for Profile CRUD operations and queries.
 * 
 * <p>This class follows the MVVM Repository pattern as the single source of truth
 * for profile-related data operations. All database write operations are executed
 * on background threads using {@link AppExecutors#diskIO()}. Query operations return
 * LiveData which handles asynchronous execution automatically via Room's background
 * thread pool.</p>
 * 
 * <p>Key responsibilities:</p>
 * <ul>
 *   <li>CRUD operations: insert, update, delete profiles</li>
 *   <li>Query operations: retrieve profile by user ID or profile ID</li>
 *   <li>Background thread execution for blocking operations</li>
 *   <li>LiveData-based query results for automatic UI updates on data changes</li>
 * </ul>
 * 
 * <p>Thread safety:</p>
 * <ul>
 *   <li>All write operations (insert/update/delete) run on diskIO() background thread</li>
 *   <li>All query operations return LiveData which executes on Room's background thread</li>
 *   <li>No manual threading needed for LiveData observers on main thread</li>
 * </ul>
 * 
 * @see AppExecutors
 * @see ProfileDao
 * @see ProfileEntity
 */
public class ProfileRepository {
    
    private final ProfileDao profileDao;
    private final AppDatabase db;
    private final AppExecutors executors;
    
    /**
     * Constructs ProfileRepository with application context.
     * 
     * <p>Initializes database instance, DAO, and executor pools. Uses application context
     * to prevent memory leaks from activity references.</p>
     * 
     * @param application The application context for database access
     */
    public ProfileRepository(Application application) {
        this.db = AppDatabase.getInstance(application);
        this.profileDao = db.profileDao();
        this.executors = AppExecutors.getInstance();
    }
    
    /**
     * Retrieves a profile by user ID as LiveData.
     * 
     * <p>Query executes asynchronously on Room's background thread pool. LiveData
     * automatically notifies observers of changes to the profile data.</p>
     * 
     * @param userId The user ID to retrieve the profile for
     * @return LiveData of the profile associated with the given user ID, or null if not found
     */
    public LiveData<ProfileEntity> getProfileByUserId(long userId) {
        return profileDao.getByUserId(userId);
    }
    
    /**
     * Updates an existing profile on background thread.
     * 
     * <p>This is a blocking operation that must run on diskIO() executor to avoid
     * blocking the main UI thread. The update operation is asynchronous from the caller's
     * perspective via the background executor.</p>
     * 
     * @param profile The ProfileEntity to update (matched by ID)
     */
    public void update(ProfileEntity profile) {
        executors.diskIO().execute(() -> {
            profileDao.update(profile);
        });
    }
    
    /**
     * Retrieves a profile by profile ID as LiveData.
     * 
     * <p>Query executes asynchronously on Room's background thread pool.</p>
     * 
     * @param id The profile ID to retrieve
     * @return LiveData of the profile with given ID, or null if not found
     */
    public LiveData<ProfileEntity> getProfileById(long id) {
        return profileDao.getById(id);
    }
    
    /**
     * Inserts a new profile on background thread.
     * 
     * <p>This is a blocking operation that must run on diskIO() executor to avoid
     * blocking the main UI thread.</p>
     * 
     * @param profile The ProfileEntity to insert
     */
    public void insert(ProfileEntity profile) {
        executors.diskIO().execute(() -> {
            profileDao.insert(profile);
        });
    }
    
    /**
     * Deletes a profile on background thread.
     * 
     * <p>This is a blocking operation that must run on diskIO() executor to avoid
     * blocking the main UI thread.</p>
     * 
     * @param profile The ProfileEntity to delete (matched by ID)
     */
    public void delete(ProfileEntity profile) {
        executors.diskIO().execute(() -> {
            profileDao.delete(profile);
        });
    }
}
