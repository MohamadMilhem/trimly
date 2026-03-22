package com.trimly.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.trimly.data.Resource;
import com.trimly.data.local.entity.AvailabilitySlotEntity;
import com.trimly.data.local.entity.BookingEntity;
import com.trimly.data.repository.AvailabilitySlotRepository;
import com.trimly.data.repository.BookingRepository;
import com.trimly.util.AppExecutors;

import java.util.List;

/**
 * ViewModel for booking operations and availability slot management.
 * 
 * <p>Extends AndroidViewModel to access Application context for initializing
 * BookingRepository and AvailabilitySlotRepository. Acts as a thin layer between the UI
 * and the Repositories, delegating all business logic to repositories while managing
 * data exposure through LiveData fields.</p>
 * 
 * <p>Responsibilities:</p>
 * <ul>
 *   <li>Expose available slots via LiveData</li>
 *   <li>Load available slots filtered by barbershop, service, and date</li>
 *   <li>Create bookings atomically via repository transaction</li>
 *   <li>Cancel bookings atomically via repository transaction</li>
 *   <li>Expose booking operation results (create/cancel) with Resource wrapper for status tracking</li>
 * </ul>
 * 
 * <p>Thread safety:</p>
 * <ul>
 *   <li>BookingRepository and AvailabilitySlotRepository handle all blocking operations on background threads</li>
 *   <li>ViewModel doesn't perform any direct database operations</li>
 *   <li>LiveData automatically notifies observers on main thread of data changes</li>
 * </ul>
 */
public class BookingViewModel extends AndroidViewModel {
    
    private final BookingRepository bookingRepository;
    private final AvailabilitySlotRepository slotRepository;
    private final AppExecutors executors;
    
    private final MutableLiveData<List<AvailabilitySlotEntity>> availableSlots;
    private final MutableLiveData<Resource<BookingEntity>> bookingResult;
    
    /**
     * Constructs BookingViewModel with application context.
     * 
     * <p>Initializes BookingRepository, AvailabilitySlotRepository, and LiveData fields.
     * Uses application context to prevent memory leaks from activity references.</p>
     * 
     * @param application The application context
     */
    public BookingViewModel(Application application) {
        super(application);
        this.bookingRepository = new BookingRepository(application);
        this.slotRepository = new AvailabilitySlotRepository(application);
        this.executors = AppExecutors.getInstance();
        this.availableSlots = new MutableLiveData<>();
        this.bookingResult = new MutableLiveData<>();
    }
    
    /**
     * Returns available slots as LiveData.
     * 
     * <p>Contains availability slots matching the current filter criteria (barbershop, service, date).
     * LiveData automatically notifies observers when slots are updated. Initially
     * empty until loadAvailableSlots() is called.</p>
     * 
     * @return LiveData of available slots
     */
    public LiveData<List<AvailabilitySlotEntity>> getAvailableSlots() {
        return availableSlots;
    }
    
    /**
     * Returns booking operation result as LiveData wrapped in Resource.
     * 
     * <p>Contains the result of create/cancel booking operations with status tracking.
     * Status values:</p>
     * <ul>
     *   <li>LOADING: Operation in progress</li>
     *   <li>SUCCESS: Operation completed, data contains the booking result</li>
     *   <li>ERROR: Operation failed, message contains error details</li>
     * </ul>
     * 
     * @return LiveData of Resource wrapping booking operation result
     */
    public LiveData<Resource<BookingEntity>> getBookingResult() {
        return bookingResult;
    }
    
    /**
     * Returns a LiveData list of bookings for a specific user.
     * 
     * @param userId The user ID to get bookings for
     * @return LiveData of user bookings
     */
    public LiveData<List<BookingEntity>> getBookingsByUserId(long userId) {
        return bookingRepository.getBookingsByUserId(userId);
    }
    
    /**
     * Loads available slots filtered by barbershop, service, and date.
     * 
     * <p>Queries the AvailabilitySlotRepository for slots matching the specified criteria.
     * The query executes asynchronously on Room's background thread pool. Results are
     * automatically posted to main thread and observed via getAvailableSlots().</p>
     * 
     * @param barbershopId The barbershop ID to filter by
     * @param serviceId The service ID to filter by (for future slot scheduling per service)
     * @param date The date to filter by (for future date-based slot filtering)
     */
    public void loadAvailableSlots(long barbershopId, long serviceId, long date) {
        // Query available (not booked) slots for the barbershop
        LiveData<List<AvailabilitySlotEntity>> slotLiveData = 
            slotRepository.getAvailableSlotsByBarbershop(barbershopId, false);
        
        // Observe and update the availableSlots LiveData
        slotLiveData.observeForever(slots -> {
            availableSlots.setValue(slots);
        });
    }
    
    /**
     * Creates a booking atomically with slot reservation.
     * 
     * <p>Delegates to BookingRepository.createBooking() which ensures atomic transaction:
     * <ol>
     *   <li>Query for available slot matching barbershopId + startTime</li>
     *   <li>Verify slot is not already booked (prevent double-booking)</li>
     *   <li>Create booking entity</li>
     *   <li>Mark slot as booked</li>
     * </ol>
     * 
     * Posts operation status to bookingResult LiveData. UI observes this result to display
     * loading, success, or error states to the user.</p>
     * 
     * @param booking BookingEntity with barbershopId and startTime set
     */
    public void createBooking(BookingEntity booking) {
        // Set LOADING state
        bookingResult.setValue(Resource.loading(null));
        
        // Execute booking creation on background thread
        executors.diskIO().execute(() -> {
            try {
                bookingRepository.createBooking(booking);
                // Post success result on main thread
                bookingResult.postValue(Resource.success(booking));
            } catch (IllegalStateException e) {
                // Post error result on main thread
                bookingResult.postValue(Resource.error(e.getMessage(), null));
            } catch (Exception e) {
                bookingResult.postValue(Resource.error("Booking creation failed: " + e.getMessage(), null));
            }
        });
    }
    
    /**
     * Cancels a booking atomically and frees the slot.
     * 
     * <p>Delegates to BookingRepository.cancelBooking() which ensures atomic transaction:
     * <ol>
     *   <li>Retrieve booking by ID</li>
     *   <li>Update booking status to "CANCELLED"</li>
     *   <li>Find corresponding slot by barbershopId + startTime</li>
     *   <li>Mark slot as available (isBooked = false)</li>
     * </ol>
     * 
     * Posts operation status to bookingResult LiveData. UI observes this result to display
     * loading, success, or error states to the user.</p>
     * 
     * @param bookingId The booking ID to cancel
     */
    public void cancelBooking(long bookingId) {
        // Set LOADING state
        bookingResult.setValue(Resource.loading(null));
        
        // Execute booking cancellation on background thread
        executors.diskIO().execute(() -> {
            try {
                bookingRepository.cancelBooking(bookingId);
                // Create a minimal BookingEntity with the cancelled booking ID for success result
                BookingEntity cancelledBooking = new BookingEntity();
                cancelledBooking.setId(bookingId);
                // Post success result on main thread
                bookingResult.postValue(Resource.success(cancelledBooking));
            } catch (IllegalStateException e) {
                // Post error result on main thread
                bookingResult.postValue(Resource.error(e.getMessage(), null));
            } catch (Exception e) {
                bookingResult.postValue(Resource.error("Booking cancellation failed: " + e.getMessage(), null));
            }
        });
    }
}
