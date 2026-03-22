package com.trimly.util;

import android.os.Handler;
import android.os.Looper;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Global executor pools for the whole application.
 * Single-thread executor for disk I/O (Room database operations).
 * Main thread handler for UI updates.
 */
public class AppExecutors {
    private static final Object LOCK = new Object();
    private static AppExecutors sInstance;
    
    private final Executor diskIO;
    private final Executor mainThread;
    
    private AppExecutors(Executor diskIO, Executor mainThread) {
        this.diskIO = diskIO;
        this.mainThread = mainThread;
    }
    
    public static AppExecutors getInstance() {
        if (sInstance == null) {
            synchronized (LOCK) {
                if (sInstance == null) {
                    sInstance = new AppExecutors(
                        Executors.newSingleThreadExecutor(),
                        new MainThreadExecutor()
                    );
                }
            }
        }
        return sInstance;
    }
    
    public Executor diskIO() {
        return diskIO;
    }
    
    public Executor mainThread() {
        return mainThread;
    }
    
    private static class MainThreadExecutor implements Executor {
        private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());
        
        @Override
        public void execute(Runnable command) {
            mainThreadHandler.post(command);
        }
    }
}
