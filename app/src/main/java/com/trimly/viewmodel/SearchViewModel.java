package com.trimly.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;

import com.trimly.data.repository.BarbershopRepository;
import com.trimly.data.local.entity.BarbershopEntity;

import java.util.List;

public class SearchViewModel extends AndroidViewModel {
    
    private final BarbershopRepository barbershopRepository;
    private final MediatorLiveData<List<BarbershopEntity>> searchResults;
    private LiveData<List<BarbershopEntity>> currentSource;
    
    public SearchViewModel(Application application) {
        super(application);
        this.barbershopRepository = new BarbershopRepository(application);
        this.searchResults = new MediatorLiveData<>();
    }
    
    public LiveData<List<BarbershopEntity>> getSearchResults() {
        return searchResults;
    }
    
    public void search(String query) {
        if (query == null || query.trim().isEmpty()) {
            removeCurrentSource();
            searchResults.setValue(null);
            return;
        }
        
        LiveData<List<BarbershopEntity>> newSource = barbershopRepository.searchByName(query.trim());
        swapSource(newSource);
    }
    
    public void filterByRating(float minRating) {
        LiveData<List<BarbershopEntity>> newSource = barbershopRepository.filterByRating(minRating);
        swapSource(newSource);
    }
    
    public void resetFilters() {
        removeCurrentSource();
        searchResults.setValue(null);
    }

    private void swapSource(LiveData<List<BarbershopEntity>> newSource) {
        removeCurrentSource();
        currentSource = newSource;
        searchResults.addSource(currentSource, searchResults::setValue);
    }

    private void removeCurrentSource() {
        if (currentSource != null) {
            searchResults.removeSource(currentSource);
            currentSource = null;
        }
    }
}
