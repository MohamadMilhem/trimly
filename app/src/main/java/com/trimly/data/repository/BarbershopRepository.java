package com.trimly.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;

import com.trimly.data.local.AppDatabase;
import com.trimly.data.local.dao.BarbershopDao;
import com.trimly.data.local.entity.BarbershopEntity;
import com.trimly.util.AppExecutors;

import java.util.List;

/**
 * Repository for Barbershop CRUD operations and search/filtering.
 * 
 * <p>This class follows the MVVM Repository pattern as the single source of truth
 * for barbershop-related data operations. All database write operations are executed
 * on background threads using {@link AppExecutors#diskIO()}. Query operations return
 * LiveData which handles asynchronous execution automatically via Room's background
 * thread pool.</p>
 * 
 * <p>Key responsibilities:</p>
 * <ul>
 *   <li>CRUD operations: insert, update, delete barbershops</li>
 *   <li>Query operations: retrieve all barbershops, get by ID, search by name, filter by rating</li>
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
 * @see BarbershopDao
 * @see BarbershopEntity
 */
public class BarbershopRepository {
    
    private final BarbershopDao barbershopDao;
    private final AppDatabase db;
    private final AppExecutors executors;
    
    /**
     * Constructs BarbershopRepository with application context.
     * 
     * <p>Initializes database instance, DAO, and executor pools. Uses application context
     * to prevent memory leaks from activity references.</p>
     * 
     * @param application The application context for database access
     */
    public BarbershopRepository(Application application) {
        this.db = AppDatabase.getInstance(application);
        this.barbershopDao = db.barbershopDao();
        this.executors = AppExecutors.getInstance();
    }
    
    /**
     * Returns all barbershops as LiveData.
     * 
     * <p>Query executes asynchronously on Room's background thread pool. LiveData
     * automatically notifies observers of changes to the data.</p>
     * 
     * @return LiveData of all barbershops in the database
     */
    public LiveData<List<BarbershopEntity>> getAllBarbershops() {
        return barbershopDao.getAll();
    }
    
    /**
     * Returns single barbershop by ID as LiveData.
     * 
     * <p>Query executes asynchronously on Room's background thread pool.</p>
     * 
     * @param id The barbershop ID to retrieve
     * @return LiveData of the barbershop with given ID, or null if not found
     */
    public LiveData<BarbershopEntity> getBarbershopById(long id) {
        return barbershopDao.getById(id);
    }
    
    /**
     * Inserts a new barbershop on background thread.
     * 
     * <p>This is a blocking operation that must run on diskIO() executor to avoid
     * blocking the main UI thread. The insert operation is asynchronous from the caller's
     * perspective via the background executor.</p>
     * 
     * @param barbershop The BarbershopEntity to insert
     */
    public void insert(BarbershopEntity barbershop) {
        executors.diskIO().execute(() -> {
            barbershopDao.insert(barbershop);
        });
    }
    
    /**
     * Updates an existing barbershop on background thread.
     * 
     * <p>This is a blocking operation that must run on diskIO() executor to avoid
     * blocking the main UI thread.</p>
     * 
     * @param barbershop The BarbershopEntity to update (matched by ID)
     */
    public void update(BarbershopEntity barbershop) {
        executors.diskIO().execute(() -> {
            barbershopDao.update(barbershop);
        });
    }
    
    /**
     * Deletes a barbershop on background thread.
     * 
     * <p>This is a blocking operation that must run on diskIO() executor to avoid
     * blocking the main UI thread.</p>
     * 
     * @param barbershop The BarbershopEntity to delete (matched by ID)
     */
    public void delete(BarbershopEntity barbershop) {
        executors.diskIO().execute(() -> {
            barbershopDao.delete(barbershop);
        });
    }
    
    /**
     * Searches barbershops by name (case-insensitive substring match).
     * 
     * <p>Query executes asynchronously on Room's background thread pool. The search
     * uses SQL LIKE operator with wildcards for flexible substring matching.</p>
     * 
     * @param query The search string to match against barbershop names
     * @return LiveData of barbershops matching the search query
     */
    public LiveData<List<BarbershopEntity>> searchByName(String query) {
        return barbershopDao.searchByName(query);
    }
    
    /**
     * Filters barbershops by minimum rating threshold.
     * 
     * <p>Query executes asynchronously on Room's background thread pool. Returns all
     * barbershops with a rating greater than or equal to the specified minimum.</p>
     * 
     * @param minRating The minimum rating threshold (inclusive)
     * @return LiveData of barbershops meeting or exceeding the minimum rating
     */
    public LiveData<List<BarbershopEntity>> filterByRating(float minRating) {
        return barbershopDao.filterByRating(minRating);
    }
    
    /**
     * Returns all barbershops owned by a specific user as LiveData.
     * 
     * <p>Query executes asynchronously on Room's background thread pool. Used for
     * the barbershop owner to view and manage their owned barbershops.</p>
     * 
     * @param ownerId The ID of the barbershop owner
     * @return LiveData of barbershops owned by the specified user
     */
    public LiveData<List<BarbershopEntity>> getByOwnerId(long ownerId) {
        return barbershopDao.getByOwnerId(ownerId);
    }

    /**
     * Returns all barbershops favorited by a specific user as LiveData.
     * 
     * <p>Query executes asynchronously on Room's background thread pool. Results are
     * ordered by favorite creation date (most recent first). Uses SQL JOIN between
     * favorites and barbershops tables.</p>
     * 
     * @param userId The ID of the user whose favorites to retrieve
     * @return LiveData of barbershops favorited by the specified user
     */
    public LiveData<List<BarbershopEntity>> getFavoriteBarbershops(long userId) {
        return barbershopDao.getFavoriteBarbershops(userId);
    }
}
