package com.trimly.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.trimly.data.Resource;
import com.trimly.data.local.entity.BarbershopEntity;
import com.trimly.data.repository.BarbershopRepository;
import com.trimly.data.repository.FavoriteRepository;
import com.trimly.util.AppExecutors;
import com.trimly.util.SessionManager;

import java.util.List;

/**
 * ViewModel for managing user favorite barbershops.
 * 
 * <p>This ViewModel provides operations for:</p>
 * <ul>
 *   <li>Retrieving list of favorite barbershops for current user</li>
 *   <li>Checking if a specific barbershop is favorited</li>
 *   <li>Toggling favorite status (add if not favorite, remove if already favorite)</li>
 * </ul>
 * 
 * <p>All operations are user-scoped via SessionManager.getUserId(), simplifying the API
 * so callers don't need to manage user IDs.</p>
 */
public class FavoriteViewModel extends AndroidViewModel {
    
    private final FavoriteRepository favoriteRepository;
    private final BarbershopRepository barbershopRepository;
    private final SessionManager sessionManager;
    private final AppExecutors executors;
    
    private final MutableLiveData<Resource<Void>> toggleFavoriteResult;
    
    /**
     * Constructs FavoriteViewModel with dependency injection.
     * 
     * @param application Application context for repository initialization
     */
    public FavoriteViewModel(@NonNull Application application) {
        super(application);
        this.favoriteRepository = new FavoriteRepository(application);
        this.barbershopRepository = new BarbershopRepository(application);
        this.sessionManager = SessionManager.getInstance(application);
        this.executors = AppExecutors.getInstance();
        this.toggleFavoriteResult = new MutableLiveData<>();
    }
    
    /**
     * Gets favorite barbershops for the current user.
     * 
     * <p>Returns full BarbershopEntity objects with all details, not just favorite records.
     * Results are ordered by most recent favorite first. LiveData automatically executes
     * the query on Room's background thread pool.</p>
     * 
     * @return LiveData of favorite barbershops for current user
     */
    public LiveData<List<BarbershopEntity>> getFavoriteBarbershops() {
        return barbershopRepository.getFavoriteBarbershops(sessionManager.getUserId());
    }
    
    /**
     * Checks if a specific barbershop is favorited by the current user.
     * 
     * <p>Returns a reactive LiveData<Boolean> that updates automatically when favorite
     * status changes. Observers can use this to toggle UI elements (e.g., heart icon).</p>
     * 
     * @param barbershopId The barbershop to check
     * @return LiveData<Boolean> true if favorited, false otherwise
     */
    public LiveData<Boolean> isFavorite(long barbershopId) {
        return favoriteRepository.isFavorite(sessionManager.getUserId(), barbershopId);
    }
    
    /**
     * Toggles favorite status for a barbershop.
     * 
     * <p>If the barbershop is already favorited, removes it. If not favorited, adds it.
     * First checks current status, then performs appropriate add/remove operation.
     * 
     * Operation flow:</p>
     * <ol>
     *   <li>Sets result to LOADING</li>
     *   <li>Checks current favorite status on background thread</li>
     *   <li>Adds favorite if not favorited, removes if already favorited</li>
     *   <li>Posts SUCCESS or ERROR result on main thread</li>
     * </ol>
     * 
     * <p>Callers should observe toggleFavoriteResult() LiveData for operation status.</p>
     * 
     * @param barbershopId The barbershop to toggle
     */
    public void toggleFavorite(long barbershopId) {
        toggleFavoriteResult.setValue(Resource.loading(null));
        
        long userId = sessionManager.getUserId();
        
        executors.diskIO().execute(() -> {
            try {
                Boolean isFav = favoriteRepository.isFavoriteDirect(userId, barbershopId);
                
                if (isFav != null && isFav) {
                    favoriteRepository.removeFavorite(userId, barbershopId);
                } else {
                    favoriteRepository.addFavorite(userId, barbershopId);
                }
                
                executors.mainThread().execute(() -> 
                    toggleFavoriteResult.setValue(Resource.success(null))
                );
            } catch (Exception e) {
                executors.mainThread().execute(() -> 
                    toggleFavoriteResult.setValue(Resource.error("Failed to toggle favorite: " + e.getMessage(), null))
                );
            }
        });
    }
    
    /**
     * Gets the result of the last toggleFavorite operation.
     * 
     * @return LiveData of Resource<Void> with LOADING, SUCCESS, or ERROR state
     */
    public LiveData<Resource<Void>> getToggleFavoriteResult() {
        return toggleFavoriteResult;
    }
}
