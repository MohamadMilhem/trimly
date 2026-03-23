package com.trimly.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;

import com.trimly.data.local.AppDatabase;
import com.trimly.data.local.dao.FavoriteDao;
import com.trimly.data.local.entity.FavoriteEntity;
import com.trimly.util.AppExecutors;

import java.util.List;

/**
 * Repository for user favorite barbershops management.
 * 
 * <p>This class follows the MVVM Repository pattern as the single source of truth
 * for favorite-related data operations. All database write operations are executed
 * on background threads using {@link AppExecutors#diskIO()}. Query operations return
 * LiveData which handles asynchronous execution automatically via Room's background
 * thread pool.</p>
 * 
 * <p>Key responsibilities:</p>
 * <ul>
 *   <li>Add favorite barbershops with automatic timestamp</li>
 *   <li>Remove favorite barbershops by userId and barbershopId composite key</li>
 *   <li>Retrieve all favorites for a user</li>
 *   <li>Check if a barbershop is favorited by a user</li>
 *   <li>Background thread execution for all blocking database operations</li>
 *   <li>LiveData-based query results for automatic UI updates on data changes</li>
 * </ul>
 * 
 * <p>Thread safety:</p>
 * <ul>
 *   <li>All write operations (add/remove) run on diskIO() background thread</li>
 *   <li>All query operations return LiveData which executes on Room's background thread</li>
 *   <li>No manual threading needed for LiveData observers on main thread</li>
 * </ul>
 * 
 * @see AppExecutors
 * @see FavoriteDao
 * @see FavoriteEntity
 */
public class FavoriteRepository {
    
    private final FavoriteDao favoriteDao;
    private final AppDatabase db;
    private final AppExecutors executors;
    
    /**
     * Constructs FavoriteRepository with application context.
     * 
     * <p>Initializes database instance, DAO, and executor pools. Uses application context
     * to prevent memory leaks from activity references.</p>
     * 
     * @param application The application context for database access
     */
    public FavoriteRepository(Application application) {
        this.db = AppDatabase.getInstance(application);
        this.favoriteDao = db.favoriteDao();
        this.executors = AppExecutors.getInstance();
    }
    
    /**
     * Returns all favorites for a specific user as LiveData.
     * 
     * <p>Query executes asynchronously on Room's background thread pool. LiveData
     * automatically notifies observers of changes to the data.</p>
     * 
     * @param userId The user ID to retrieve favorites for
     * @return LiveData of FavoriteEntity list for the given user
     */
    public LiveData<List<FavoriteEntity>> getFavoritesByUserId(long userId) {
        return favoriteDao.getByUserId(userId);
    }
    
    /**
     * Adds a barbershop to user's favorites on background thread.
     * 
     * <p>Creates a new FavoriteEntity with automatic timestamp (System.currentTimeMillis())
     * and inserts it on diskIO() executor to avoid blocking the main UI thread.
     * If the favorite already exists (same userId + barbershopId), it will be replaced
     * due to the REPLACE conflict strategy on the insert method.</p>
     * 
     * @param userId The user ID adding the favorite
     * @param barbershopId The barbershop ID to favorite
     */
    public void addFavorite(long userId, long barbershopId) {
        executors.diskIO().execute(() -> {
            long timestamp = System.currentTimeMillis();
            FavoriteEntity favorite = new FavoriteEntity(0, userId, barbershopId, timestamp);
            favoriteDao.insert(favorite);
        });
    }
    
    /**
     * Removes a barbershop from user's favorites on background thread.
     * 
     * <p>Deletes the favorite matching the composite key (userId, barbershopId)
     * on diskIO() executor to avoid blocking the main UI thread.</p>
     * 
     * @param userId The user ID removing the favorite
     * @param barbershopId The barbershop ID to remove from favorites
     */
    public void removeFavorite(long userId, long barbershopId) {
        executors.diskIO().execute(() -> {
            favoriteDao.deleteByUserIdAndBarbershopId(userId, barbershopId);
        });
    }
    
    /**
     * Checks if a barbershop is favorited by a user as LiveData.
     * 
     * <p>Query executes asynchronously on Room's background thread pool. Returns
     * a LiveData<Boolean> that observers can subscribe to for real-time updates.</p>
     * 
     * @param userId The user ID to check
     * @param barbershopId The barbershop ID to check
     * @return LiveData of boolean indicating if the barbershop is favorited (true/false)
     */
    public LiveData<Boolean> isFavorite(long userId, long barbershopId) {
        return favoriteDao.isFavorite(userId, barbershopId);
    }
    
    /**
     * Checks if a barbershop is favorited (synchronous for background thread use).
     * 
     * <p>IMPORTANT: This method blocks and must be called from background thread only.
     * For LiveData-based checking with reactive updates, use {@link #isFavorite(long, long)}</p>
     * 
     * @param userId The user ID to check
     * @param barbershopId The barbershop ID to check
     * @return Boolean true if favorited, false otherwise (never null)
     */
    public Boolean isFavoriteDirect(long userId, long barbershopId) {
        return favoriteDao.isFavoriteDirect(userId, barbershopId);
    }
}
