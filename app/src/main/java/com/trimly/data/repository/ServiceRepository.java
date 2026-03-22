package com.trimly.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;

import com.trimly.data.local.AppDatabase;
import com.trimly.data.local.dao.ServiceDao;
import com.trimly.data.local.entity.ServiceEntity;
import com.trimly.util.AppExecutors;

import java.util.List;

/**
 * Repository for Service CRUD operations and price filtering.
 * 
 * <p>This class follows the MVVM Repository pattern as the single source of truth
 * for service-related data operations. All database write operations are executed
 * on background threads using {@link AppExecutors#diskIO()}. Query operations return
 * LiveData which handles asynchronous execution automatically via Room's background
 * thread pool.</p>
 * 
 * <p>Key responsibilities:</p>
 * <ul>
 *   <li>CRUD operations: insert, update, delete services</li>
 *   <li>Query operations: retrieve services by barbershop ID, filter by price range</li>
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
 * @see ServiceDao
 * @see ServiceEntity
 */
public class ServiceRepository {
    
    private final ServiceDao serviceDao;
    private final AppDatabase db;
    private final AppExecutors executors;
    
    /**
     * Constructs ServiceRepository with application context.
     * 
     * <p>Initializes database instance, DAO, and executor pools. Uses application context
     * to prevent memory leaks from activity references.</p>
     * 
     * @param application The application context for database access
     */
    public ServiceRepository(Application application) {
        this.db = AppDatabase.getInstance(application);
        this.serviceDao = db.serviceDao();
        this.executors = AppExecutors.getInstance();
    }
    
    /**
     * Returns all services for a given barbershop as LiveData.
     * 
     * <p>Query executes asynchronously on Room's background thread pool. LiveData
     * automatically notifies observers of changes to the data.</p>
     * 
     * @param barbershopId The barbershop ID to retrieve services for
     * @return LiveData of services belonging to the specified barbershop
     */
    public LiveData<List<ServiceEntity>> getServicesByBarbershopId(long barbershopId) {
        return serviceDao.getByBarbershopId(barbershopId);
    }
    
    /**
     * Inserts a new service on background thread.
     * 
     * <p>This is a blocking operation that must run on diskIO() executor to avoid
     * blocking the main UI thread. The insert operation is asynchronous from the caller's
     * perspective via the background executor.</p>
     * 
     * @param service The ServiceEntity to insert
     */
    public void insert(ServiceEntity service) {
        executors.diskIO().execute(() -> {
            serviceDao.insert(service);
        });
    }
    
    /**
     * Updates an existing service on background thread.
     * 
     * <p>This is a blocking operation that must run on diskIO() executor to avoid
     * blocking the main UI thread.</p>
     * 
     * @param service The ServiceEntity to update (matched by ID)
     */
    public void update(ServiceEntity service) {
        executors.diskIO().execute(() -> {
            serviceDao.update(service);
        });
    }
    
    /**
     * Deletes a service on background thread.
     * 
     * <p>This is a blocking operation that must run on diskIO() executor to avoid
     * blocking the main UI thread.</p>
     * 
     * @param service The ServiceEntity to delete (matched by ID)
     */
    public void delete(ServiceEntity service) {
        executors.diskIO().execute(() -> {
            serviceDao.delete(service);
        });
    }
    
    /**
     * Filters services by price range.
     * 
     * <p>Query executes asynchronously on Room's background thread pool. Returns all
     * services with a price between the specified minimum and maximum (inclusive).</p>
     * 
     * @param minPrice The minimum price threshold (inclusive)
     * @param maxPrice The maximum price threshold (inclusive)
     * @return LiveData of services within the specified price range
     */
    public LiveData<List<ServiceEntity>> filterByPrice(double minPrice, double maxPrice) {
        return serviceDao.filterByPrice(minPrice, maxPrice);
    }
}
