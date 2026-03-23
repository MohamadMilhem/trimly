package com.trimly.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

public class BookingViewModelFactory implements ViewModelProvider.Factory {
    private final Application application;

    public BookingViewModelFactory(Application application) {
        this.application = application;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(BookingViewModel.class)) {
            return (T) new BookingViewModel(application);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}
