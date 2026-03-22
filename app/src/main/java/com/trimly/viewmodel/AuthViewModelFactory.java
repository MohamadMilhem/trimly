package com.trimly.viewmodel;

import android.app.Application;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

/**
 * Factory for creating AuthViewModel instances with Application context.
 * 
 * <p>Implements ViewModelProvider.Factory to provide dependency injection
 * of the Application context to AuthViewModel. This prevents memory leaks
 * by ensuring the ViewModel receives the Application singleton rather than
 * Activity/Fragment references.</p>
 * 
 * <p>Usage:</p>
 * <pre>
 * AuthViewModelFactory factory = new AuthViewModelFactory(getApplication());
 * AuthViewModel viewModel = new ViewModelProvider(this, factory).get(AuthViewModel.class);
 * </pre>
 */
public class AuthViewModelFactory implements ViewModelProvider.Factory {
    
    private final Application application;
    
    /**
     * Constructs AuthViewModelFactory with application context.
     * 
     * @param application The application context to inject into AuthViewModel
     */
    public AuthViewModelFactory(Application application) {
        this.application = application;
    }
    
    /**
     * Creates a new ViewModel instance of the specified class.
     * 
     * @param modelClass The ViewModel class to instantiate
     * @return A new instance of the requested ViewModel
     * @throws IllegalArgumentException if modelClass is not AuthViewModel
     */
    @SuppressWarnings("unchecked")
    @Override
    public <T extends ViewModel> T create(Class<T> modelClass) {
        if (modelClass.isAssignableFrom(AuthViewModel.class)) {
            return (T) new AuthViewModel(application);
        }
        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
    }
}
