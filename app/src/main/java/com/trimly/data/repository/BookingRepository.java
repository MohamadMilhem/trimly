package com.trimly.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.trimly.data.local.AppDatabase;
import com.trimly.data.local.dao.BookingDao;
import com.trimly.data.local.dao.AvailabilitySlotDao;
import com.trimly.data.local.entity.BookingEntity;
import com.trimly.data.local.entity.AvailabilitySlotEntity;
import com.trimly.util.AppExecutors;
import java.util.List;

/**
 * Repository for Booking CRUD operations with atomic transaction support.
 * 
 * <p>CRITICAL: Booking creation uses runInTransaction() to ensure atomicity:
 * <ul>
 *   <li>Query for available slot matching barbershopId + startTime</li>
 *   <li>Verify slot is not already booked (prevent double-booking)</li>
 *   <li>Create booking entity</li>
 *   <li>Mark slot as booked</li>
 * </ul>
 * All steps succeed or all roll back (prevents race conditions).</p>
 * 
 * <p>Thread safety:</p>
 * <ul>
 *   <li>All write operations run on diskIO() background thread</li>
 *   <li>Queries return LiveData for automatic UI updates</li>
 *   <li>Transaction ensures atomic slot reservation</li>
 * </ul>
 * 
 * @see AppExecutors
 * @see BookingDao
 * @see AvailabilitySlotDao
 */
public class BookingRepository {
    
    private final BookingDao bookingDao;
    private final AvailabilitySlotDao availabilitySlotDao;
    private final AppDatabase db;
    private final AppExecutors executors;
    
    public BookingRepository(Application application) {
        this.db = AppDatabase.getInstance(application);
        this.bookingDao = db.bookingDao();
        this.availabilitySlotDao = db.availabilitySlotDao();
        this.executors = AppExecutors.getInstance();
    }
    
    public LiveData<List<BookingEntity>> getBookingsByUserId(long userId) {
        return bookingDao.getByClientId(userId);
    }
    
    /**
     * Creates booking atomically with slot reservation.
     * 
     * <p>Transaction ensures:</p>
     * <ol>
     *   <li>Query available slot by barbershopId + startTime (synchronous - on background thread)</li>
     *   <li>Verify slot exists and is not already booked</li>
     *   <li>Insert booking entity to database</li>
     *   <li>Mark slot as booked (isBooked = true)</li>
     * </ol>
     * 
     * <p>If any step fails (slot not found, already booked, insert failure),
     * entire operation rolls back. This prevents double-booking race conditions
     * where two clients try to book the same slot simultaneously.</p>
     * 
     * @param booking BookingEntity with barbershopId and startTime set
     * @throws IllegalStateException if slot not found or already booked
     */
    public void createBooking(BookingEntity booking) {
        executors.diskIO().execute(() -> {
            db.runInTransaction(() -> {
                AvailabilitySlotEntity slot = availabilitySlotDao.findByBarbershopAndTime(
                    booking.getBarbershopId(), booking.getStartTime()
                );
                
                if (slot == null) {
                    throw new IllegalStateException("Slot not found for barbershop " 
                        + booking.getBarbershopId() + " at time " + booking.getStartTime());
                }
                
                if (slot.isBooked()) {
                    throw new IllegalStateException("Slot already booked: " + slot.getId());
                }
                
                bookingDao.insert(booking);
                availabilitySlotDao.markAsBooked(slot.getId());
            });
        });
    }
    
    /**
     * Updates booking status with state machine validation.
     * 
     * <p>Validates that the status transition follows the booking state machine:</p>
     * <ul>
     *   <li>PENDING → CONFIRMED only</li>
     *   <li>CONFIRMED → COMPLETED, CANCELLED, NO_SHOW</li>
     * </ul>
     * 
     * <p>Retrieves current booking status, validates transition, then updates if valid.</p>
     * 
     * @param bookingId The booking ID to update
     * @param newStatus The target status
     * @throws IllegalStateException if booking not found or transition is invalid
     */
    public void updateStatus(long bookingId, String newStatus) {
        executors.diskIO().execute(() -> {
            BookingEntity booking = bookingDao.getByIdSync(bookingId);
            if (booking == null) {
                throw new IllegalStateException("Booking not found: " + bookingId);
            }
            
            validateStateTransition(booking.getStatus(), newStatus);
            bookingDao.updateStatus(bookingId, newStatus);
        });
    }
    
    /**
     * Cancels booking atomically and frees the slot.
     * 
     * <p>Transaction ensures:</p>
     * <ol>
     *   <li>Retrieve booking by ID (synchronous)</li>
     *   <li>Update booking status to "CANCELLED"</li>
     *   <li>Find corresponding slot by barbershopId + startTime</li>
     *   <li>Mark slot as available (isBooked = false)</li>
     * </ol>
     * 
     * <p>If any step fails, entire operation rolls back.</p>
     * 
     * @param bookingId The booking ID to cancel
     * @throws IllegalStateException if booking not found
     */
    public void cancelBooking(long bookingId) {
        executors.diskIO().execute(() -> {
            db.runInTransaction(() -> {
                BookingEntity booking = bookingDao.getByIdSync(bookingId);
                if (booking == null) {
                    throw new IllegalStateException("Booking not found: " + bookingId);
                }
                
                bookingDao.updateStatus(bookingId, "CANCELLED");
                
                AvailabilitySlotEntity slot = availabilitySlotDao.findByBarbershopAndTime(
                    booking.getBarbershopId(), booking.getStartTime()
                );
                
                if (slot != null) {
                    availabilitySlotDao.markAsAvailable(slot.getId());
                }
            });
        });
    }
    
    /**
     * Validates booking status transition according to state machine rules.
     * 
     * <p>Valid transitions:</p>
     * <ul>
     *   <li>PENDING → CONFIRMED</li>
     *   <li>CONFIRMED → COMPLETED, CANCELLED, NO_SHOW</li>
     * </ul>
     * 
     * <p>All other transitions are invalid and will throw IllegalStateException.</p>
     * 
     * @param currentStatus Current booking status
     * @param newStatus Target status
     * @throws IllegalStateException if transition is invalid
     */
    static void validateStateTransition(String currentStatus, String newStatus) {
        if (currentStatus == null || newStatus == null) {
            throw new IllegalStateException("Status cannot be null");
        }
        
        boolean isValid = false;
        
        if ("PENDING".equals(currentStatus)) {
            isValid = "CONFIRMED".equals(newStatus);
        } else if ("CONFIRMED".equals(currentStatus)) {
            isValid = "COMPLETED".equals(newStatus) || 
                      "CANCELLED".equals(newStatus) || 
                      "NO_SHOW".equals(newStatus);
        }
        
        if (!isValid) {
            throw new IllegalStateException(
                "Invalid status transition: " + currentStatus + " → " + newStatus
            );
        }
    }
}
