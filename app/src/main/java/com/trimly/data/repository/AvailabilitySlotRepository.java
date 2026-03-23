package com.trimly.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;

import com.trimly.data.local.AppDatabase;
import com.trimly.data.local.dao.AvailabilitySlotDao;
import com.trimly.data.local.entity.AvailabilitySlotEntity;
import com.trimly.util.AppExecutors;

import java.util.List;

/**
 * Repository for AvailabilitySlot CRUD operations and availability queries.
 * 
 * <p>This class follows the MVVM Repository pattern as the single source of truth
 * for availability slot-related data operations. All database write operations are executed
 * on background threads using {@link AppExecutors#diskIO()}. Query operations return
 * LiveData which handles asynchronous execution automatically via Room's background
 * thread pool.</p>
 * 
 * <p>Key responsibilities:</p>
 * <ul>
 *   <li>CRUD operations: insert, update, delete availability slots</li>
 *   <li>Query operations: retrieve available slots by barbershop and date, get by ID</li>
 *   <li>Booking status management: mark slots as booked or available</li>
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
 * @see AvailabilitySlotDao
 * @see AvailabilitySlotEntity
 */
public class AvailabilitySlotRepository {
    
    private final AvailabilitySlotDao availabilitySlotDao;
    private final AppDatabase db;
    private final AppExecutors executors;
    
    /**
     * Constructs AvailabilitySlotRepository with application context.
     * 
     * <p>Initializes database instance, DAO, and executor pools. Uses application context
     * to prevent memory leaks from activity references.</p>
     * 
     * @param application The application context for database access
     */
    public AvailabilitySlotRepository(Application application) {
        this.db = AppDatabase.getInstance(application);
        this.availabilitySlotDao = db.availabilitySlotDao();
        this.executors = AppExecutors.getInstance();
    }
    
    /**
     * Returns all slots for a given barbershop as LiveData.
     * 
     * <p>Query executes asynchronously on Room's background thread pool. Returns all
     * slots for the specified barbershop regardless of booking status.
     * LiveData automatically notifies observers of changes to the data.</p>
     * 
     * @param barbershopId The barbershop ID to retrieve slots for
     * @return LiveData of all slots belonging to the specified barbershop
     */
    public LiveData<List<AvailabilitySlotEntity>> getByBarbershopId(long barbershopId) {
        return availabilitySlotDao.getByBarbershopId(barbershopId);
    }
    
    /**
     * Returns available slots for a given barbershop as LiveData.
     * 
     * <p>Query executes asynchronously on Room's background thread pool. Returns all
     * slots for the specified barbershop that are not booked (isBooked = false).
     * LiveData automatically notifies observers of changes to the data.</p>
     * 
     * @param barbershopId The barbershop ID to retrieve available slots for
     * @param isBooked The booking status filter (false for available slots)
     * @return LiveData of available slots belonging to the specified barbershop
     */
    public LiveData<List<AvailabilitySlotEntity>> getAvailableSlotsByBarbershop(long barbershopId, boolean isBooked) {
        return availabilitySlotDao.getAvailableSlots(barbershopId, isBooked);
    }
    
    /**
     * Returns a single availability slot by ID as LiveData.
     * 
     * <p>Query executes asynchronously on Room's background thread pool.</p>
     * 
     * @param id The availability slot ID to retrieve
     * @return LiveData of the slot with given ID, or null if not found
     */
    public LiveData<AvailabilitySlotEntity> getSlotById(long id) {
        return availabilitySlotDao.getById(id);
    }
    
    /**
     * Inserts a new availability slot on background thread.
     * 
     * <p>This is a blocking operation that must run on diskIO() executor to avoid
     * blocking the main UI thread. The insert operation is asynchronous from the caller's
     * perspective via the background executor.</p>
     * 
     * @param slot The AvailabilitySlotEntity to insert
     */
    public void insert(AvailabilitySlotEntity slot) {
        executors.diskIO().execute(() -> {
            availabilitySlotDao.insert(slot);
        });
    }
    
    /**
     * Updates an existing availability slot on background thread.
     * 
     * <p>This is a blocking operation that must run on diskIO() executor to avoid
     * blocking the main UI thread.</p>
     * 
     * @param slot The AvailabilitySlotEntity to update (matched by ID)
     */
    public void update(AvailabilitySlotEntity slot) {
        executors.diskIO().execute(() -> {
            availabilitySlotDao.update(slot);
        });
    }
    
    /**
     * Deletes an availability slot on background thread.
     * 
     * <p>This is a blocking operation that must run on diskIO() executor to avoid
     * blocking the main UI thread.</p>
     * 
     * @param slot The AvailabilitySlotEntity to delete (matched by ID)
     */
    public void delete(AvailabilitySlotEntity slot) {
        executors.diskIO().execute(() -> {
            availabilitySlotDao.delete(slot);
        });
    }
    
    /**
     * Marks an availability slot as booked on background thread.
     * 
     * <p>This is a blocking operation that must run on diskIO() executor to avoid
     * blocking the main UI thread. Updates the isBooked status to true for the slot.</p>
     * 
     * @param slotId The ID of the slot to mark as booked
     */
    public void markAsBooked(long slotId) {
        executors.diskIO().execute(() -> {
            availabilitySlotDao.markAsBooked(slotId);
        });
    }
    
    /**
     * Marks an availability slot as available on background thread.
     * 
     * <p>This is a blocking operation that must run on diskIO() executor to avoid
     * blocking the main UI thread. Updates the isBooked status to false for the slot.</p>
     * 
     * @param slotId The ID of the slot to mark as available
     */
    public void markAsAvailable(long slotId) {
        executors.diskIO().execute(() -> {
            availabilitySlotDao.markAsAvailable(slotId);
        });
    }
}
