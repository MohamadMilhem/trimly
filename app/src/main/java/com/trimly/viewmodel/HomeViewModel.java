package com.trimly.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.trimly.data.repository.BarbershopRepository;
import com.trimly.data.repository.BookingRepository;
import com.trimly.data.local.entity.BarbershopEntity;
import com.trimly.data.local.entity.BookingEntity;
import com.trimly.util.SessionManager;

import java.util.List;

/**
 * ViewModel for home screen data presentation.
 * 
 * <p>Extends AndroidViewModel to access Application context for initializing
 * BarbershopRepository, BookingRepository, and SessionManager. Acts as a thin layer
 * between the UI and the Repositories, delegating all business logic to repositories
 * while managing data exposure through LiveData fields.</p>
 * 
 * <p>Responsibilities:</p>
 * <ul>
 *   <li>Expose featured barbershops (top-rated, 4+ stars) via LiveData</li>
 *   <li>Expose current user's bookings via LiveData</li>
 *   <li>Delegate filtering and querying to appropriate repositories</li>
 * </ul>
 * 
 * <p>Thread safety:</p>
 * <ul>
 *   <li>BarbershopRepository and BookingRepository handle all blocking operations on background threads</li>
 *   <li>ViewModel doesn't perform any direct database operations</li>
 *   <li>LiveData automatically notifies observers on main thread of data changes</li>
 * </ul>
 */
public class HomeViewModel extends AndroidViewModel {
    
    private final BarbershopRepository barbershopRepository;
    private final BookingRepository bookingRepository;
    private final LiveData<List<BarbershopEntity>> featuredBarbershops;
    private final LiveData<List<BookingEntity>> upcomingBookings;
    
    /**
     * Constructs HomeViewModel with application context.
     * 
     * <p>Initializes BarbershopRepository and BookingRepository. Uses application context
     * to prevent memory leaks from activity references. Loads featured barbershops and
     * current user's bookings immediately upon construction.</p>
     * 
     * @param application The application context
     */
    public HomeViewModel(Application application) {
        super(application);
        this.barbershopRepository = new BarbershopRepository(application);
        this.bookingRepository = new BookingRepository(application);
        
        // Load featured barbershops (4.0+ rating)
        this.featuredBarbershops = barbershopRepository.filterByRating(4.0f);
        
        // Load current user's bookings
        SessionManager sessionManager = SessionManager.getInstance(application);
        long userId = sessionManager.getUserId();
        this.upcomingBookings = bookingRepository.getBookingsByUserId(userId);
    }
    
    /**
     * Returns featured barbershops as LiveData.
     * 
     * <p>Featured barbershops are defined as those with a rating of 4.0 or higher.
     * Query executes asynchronously on Room's background thread pool. LiveData automatically
     * notifies observers when the underlying data changes (e.g., after a new rating is added).</p>
     * 
     * @return LiveData of featured barbershops (rating >= 4.0)
     */
    public LiveData<List<BarbershopEntity>> getFeaturedBarbershops() {
        return featuredBarbershops;
    }
    
    /**
     * Returns current user's bookings as LiveData.
     * 
     * <p>Returns all bookings for the currently logged-in user, retrieved via SessionManager.
     * Query executes asynchronously on Room's background thread pool. LiveData automatically
     * notifies observers when bookings are added, updated, or deleted. The UI layer can
     * further filter this list by status (e.g., show only CONFIRMED bookings) as needed.</p>
     * 
     * @return LiveData of user's bookings
     */
    public LiveData<List<BookingEntity>> getUpcomingBookings() {
        return upcomingBookings;
    }
}
