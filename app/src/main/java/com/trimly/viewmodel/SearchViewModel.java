package com.trimly.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.trimly.data.repository.BarbershopRepository;
import com.trimly.data.local.entity.BarbershopEntity;

import java.util.List;

/**
 * ViewModel for barbershop search and filtering functionality.
 * 
 * <p>Extends AndroidViewModel to access Application context for initializing
 * BarbershopRepository. Acts as a thin layer between the UI and the Repository,
 * delegating all search and filter business logic to the repository while managing
 * data exposure through LiveData fields.</p>
 * 
 * <p>Responsibilities:</p>
 * <ul>
 *   <li>Expose search results via LiveData</li>
 *   <li>Delegate search operations to BarbershopRepository</li>
 *   <li>Delegate filtering operations to BarbershopRepository</li>
 *   <li>Provide method to reset filters and reload all barbershops</li>
 * </ul>
 * 
 * <p>Thread safety:</p>
 * <ul>
 *   <li>BarbershopRepository handles all blocking operations on background threads</li>
 *   <li>ViewModel doesn't perform any direct database operations</li>
 *   <li>LiveData automatically notifies observers on main thread of data changes</li>
 * </ul>
 */
public class SearchViewModel extends AndroidViewModel {
    
    private final BarbershopRepository barbershopRepository;
    private final MutableLiveData<List<BarbershopEntity>> searchResults;
    
    /**
     * Constructs SearchViewModel with application context.
     * 
     * <p>Initializes BarbershopRepository and search results LiveData. Uses application
     * context to prevent memory leaks from activity references.</p>
     * 
     * @param application The application context
     */
    public SearchViewModel(Application application) {
        super(application);
        this.barbershopRepository = new BarbershopRepository(application);
        this.searchResults = new MutableLiveData<>();
    }
    
    /**
     * Returns search results as LiveData.
     * 
     * <p>Contains barbershops matching the current search query or filter criteria.
     * LiveData automatically notifies observers when results are updated. Initially
     * empty until search() or filterByRating() is called.</p>
     * 
     * @return LiveData of barbershops matching search/filter criteria
     */
    public LiveData<List<BarbershopEntity>> getSearchResults() {
        return searchResults;
    }
    
    /**
     * Searches barbershops by name query.
     * 
     * <p>Delegates to BarbershopRepository.searchByName(query) to perform case-insensitive
     * substring search. The query executes asynchronously on Room's background thread pool.
     * Results are automatically posted to main thread and observed via getSearchResults().</p>
     * 
     * @param query The search string to match against barbershop names (can be empty or null)
     */
    public void search(String query) {
        if (query == null || query.trim().isEmpty()) {
            searchResults.setValue(null);
            return;
        }
        
        LiveData<List<BarbershopEntity>> results = barbershopRepository.searchByName(query.trim());
        results.observeForever(value -> searchResults.setValue(value));
    }
    
    /**
     * Filters barbershops by minimum rating threshold.
     * 
     * <p>Delegates to BarbershopRepository.filterByRating(minRating) to filter by minimum
     * rating. The query executes asynchronously on Room's background thread pool.
     * Results are automatically posted to main thread and observed via getSearchResults().</p>
     * 
     * @param minRating The minimum rating threshold (inclusive, e.g., 3.5f for 3.5+ stars)
     */
    public void filterByRating(float minRating) {
        LiveData<List<BarbershopEntity>> results = barbershopRepository.filterByRating(minRating);
        results.observeForever(value -> searchResults.setValue(value));
    }
    
    /**
     * Resets all filters and clears search results.
     * 
     * <p>Clears the current search results, allowing the UI to reset to initial state.
     * Call this when user navigates away from search screen or explicitly requests to
     * clear filters.</p>
     */
    public void resetFilters() {
        searchResults.setValue(null);
    }
}
