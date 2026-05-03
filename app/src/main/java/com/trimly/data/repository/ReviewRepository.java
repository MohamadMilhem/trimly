package com.trimly.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;

import com.trimly.data.local.AppDatabase;
import com.trimly.data.local.dao.BarbershopDao;
import com.trimly.data.local.dao.ReviewDao;
import com.trimly.data.local.entity.ReviewEntity;
import com.trimly.data.local.entity.ReviewWithProfile;
import com.trimly.util.AppExecutors;

import java.util.List;

/**
 * Repository for Review CRUD operations and rating management.
 * 
 * <p>This class follows the MVVM Repository pattern as the single source of truth
 * for review-related data operations. All database write operations are executed
 * on background threads using {@link AppExecutors#diskIO()}. Query operations return
 * LiveData which handles asynchronous execution automatically via Room's background
 * thread pool.</p>
 * 
 * <p>Key responsibilities:</p>
 * <ul>
 *   <li>CRUD operations: insert, update, delete reviews</li>
 *   <li>Query operations: retrieve reviews by barbershop ID</li>
 *   <li>Rating management: calculate average rating and update barbershop rating</li>
 *   <li>Background thread execution for blocking operations</li>
 *   <li>LiveData-based query results for automatic UI updates on data changes</li>
 * </ul>
 * 
 * <p>Thread safety:</p>
 * <ul>
 *   <li>All write operations (insert/update/delete) run on diskIO() background thread</li>
 *   <li>All query operations return LiveData which executes on Room's background thread</li>
 *   <li>Rating updates run on diskIO() to avoid blocking the main thread</li>
 *   <li>No manual threading needed for LiveData observers on main thread</li>
 * </ul>
 * 
 * @see AppExecutors
 * @see ReviewDao
 * @see BarbershopDao
 * @see ReviewEntity
 */
public class ReviewRepository {
    
    private final ReviewDao reviewDao;
    private final BarbershopDao barbershopDao;
    private final AppDatabase db;
    private final AppExecutors executors;
    
    /**
     * Constructs ReviewRepository with application context.
     * 
     * <p>Initializes database instance, DAOs, and executor pools. Uses application context
     * to prevent memory leaks from activity references.</p>
     * 
     * @param application The application context for database access
     */
    public ReviewRepository(Application application) {
        this.db = AppDatabase.getInstance(application);
        this.reviewDao = db.reviewDao();
        this.barbershopDao = db.barbershopDao();
        this.executors = AppExecutors.getInstance();
    }
    
     /**
      * Returns all reviews for a specific barbershop as LiveData.
      * 
      * <p>Query executes asynchronously on Room's background thread pool. LiveData
      * automatically notifies observers of changes to the data.</p>
      * 
      * @param barbershopId The ID of the barbershop to retrieve reviews for
      * @return LiveData of all reviews for the given barbershop
       */
      public LiveData<List<ReviewEntity>> getReviewsByBarbershop(long barbershopId) {
          return reviewDao.getByBarbershopId(barbershopId);
      }

      public LiveData<List<ReviewWithProfile>> getReviewsWithProfile(long barbershopId) {
          return reviewDao.getByBarbershopIdWithProfile(barbershopId);
      }
     
     /**
      * Returns the review for a specific booking as LiveData.
      * 
      * <p>Query executes asynchronously on Room's background thread pool. LiveData
      * automatically notifies observers of changes to the data. Each booking can have
      * at most one review per user due to the unique constraint on (userId, bookingId).</p>
      * 
      * @param bookingId The ID of the booking to retrieve the review for
      * @return LiveData of the review for the given booking, or null if no review exists
      */
     public LiveData<ReviewEntity> getByBookingId(long bookingId) {
         return reviewDao.getByBookingId(bookingId);
     }
     
     /**
      * Inserts a new review on background thread.
     * 
     * <p>This is a blocking operation that must run on diskIO() executor to avoid
     * blocking the main UI thread. The insert operation is asynchronous from the caller's
     * perspective via the background executor.</p>
     * 
     * @param review The ReviewEntity to insert
     */
    public void insert(ReviewEntity review) {
        executors.diskIO().execute(() -> {
            reviewDao.insert(review);
        });
    }
    
    /**
     * Updates an existing review on background thread.
     * 
     * <p>This is a blocking operation that must run on diskIO() executor to avoid
     * blocking the main UI thread.</p>
     * 
     * @param review The ReviewEntity to update (matched by ID)
     */
    public void update(ReviewEntity review) {
        executors.diskIO().execute(() -> {
            reviewDao.update(review);
        });
    }
    
    /**
     * Deletes a review on background thread.
     * 
     * <p>This is a blocking operation that must run on diskIO() executor to avoid
     * blocking the main UI thread.</p>
     * 
     * @param review The ReviewEntity to delete (matched by ID)
     */
    public void delete(ReviewEntity review) {
        executors.diskIO().execute(() -> {
            reviewDao.delete(review);
        });
    }
    
    /**
     * Updates the barbershop rating based on all its reviews.
     * 
     * <p>This method calculates the average rating from all reviews for the given barbershop
     * and updates the barbershop's rating field. The operation runs on diskIO() to avoid
     * blocking the main UI thread. The average rating is computed from all non-null ratings
     * in the reviews table for the specified barbershop.</p>
     * 
     * <p>Process:</p>
     * <ol>
     *   <li>Query all reviews for the barbershop</li>
     *   <li>Calculate the average rating</li>
     *   <li>Update the barbershop's rating field via BarbershopDao.updateRating()</li>
     * </ol>
     * 
     * @param barbershopId The ID of the barbershop to update rating for
     */
    public void updateBarbershopRating(long barbershopId) {
        executors.diskIO().execute(() -> {
            List<ReviewEntity> reviews = reviewDao.getByBarbershopIdSync(barbershopId);
            
            if (reviews != null && !reviews.isEmpty()) {
                float totalRating = 0;
                for (ReviewEntity review : reviews) {
                    totalRating += review.getRating();
                }
                float averageRating = totalRating / reviews.size();
                
                barbershopDao.updateRating(barbershopId, averageRating);
            }
        });
    }
}
