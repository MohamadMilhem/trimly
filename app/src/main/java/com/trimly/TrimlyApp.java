package com.trimly;

import android.app.Application;
import com.google.android.material.color.DynamicColors;

/**
 * Application class for Trimly barber booking app.
 * 
 * Initializes Material Design 3 dynamic colors to enable
 * Android 12+ Material You theming.
 */
public class TrimlyApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        DynamicColors.applyToActivitiesIfAvailable(this);
    }
}
