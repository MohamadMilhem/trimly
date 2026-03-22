package com.trimly.data.local;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.trimly.data.local.dao.AvailabilitySlotDao;
import com.trimly.data.local.dao.BarbershopDao;
import com.trimly.data.local.dao.BookingDao;
import com.trimly.data.local.dao.FavoriteDao;
import com.trimly.data.local.dao.ProfileDao;
import com.trimly.data.local.dao.ReviewDao;
import com.trimly.data.local.dao.ServiceDao;
import com.trimly.data.local.dao.UserDao;
import com.trimly.data.local.entity.AvailabilitySlotEntity;
import com.trimly.data.local.entity.BarbershopEntity;
import com.trimly.data.local.entity.BookingEntity;
import com.trimly.data.local.entity.FavoriteEntity;
import com.trimly.data.local.entity.ProfileEntity;
import com.trimly.data.local.entity.ReviewEntity;
import com.trimly.data.local.entity.ServiceEntity;
import com.trimly.data.local.entity.UserEntity;

/**
 * Room Database singleton for the Trimly barber booking application.
 * 
 * <p>This database registers all 8 entities (User, Profile, Barbershop, Service, Booking,
 * AvailabilitySlot, Review, Favorite) and provides access to their respective DAOs.</p>
 * 
 * <p>Thread-safe singleton implementation using double-checked locking pattern.
 * TypeConverters registered for LocalDateTime serialization (epoch milliseconds).</p>
 * 
 * <p>Database schema exported to schemas/ directory (configured in build.gradle).
 * Seed data callback structure included (implementation in T1.8).</p>
 * 
 * @see UserDao
 * @see ProfileDao
 * @see BarbershopDao
 * @see ServiceDao
 * @see BookingDao
 * @see AvailabilitySlotDao
 * @see ReviewDao
 * @see FavoriteDao
 */
@Database(
    entities = {
        UserEntity.class,
        ProfileEntity.class,
        BarbershopEntity.class,
        ServiceEntity.class,
        BookingEntity.class,
        AvailabilitySlotEntity.class,
        ReviewEntity.class,
        FavoriteEntity.class
    },
    version = 1,
    exportSchema = true
)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "trimly.db";
    private static volatile AppDatabase INSTANCE;
    private static final Object LOCK = new Object();

    // Abstract DAO methods (Room generates implementations at compile time)
    
    /**
     * Returns the UserDao for user authentication and role management.
     * @return UserDao instance
     */
    public abstract UserDao userDao();

    /**
     * Returns the ProfileDao for user profile data.
     * @return ProfileDao instance
     */
    public abstract ProfileDao profileDao();

    /**
     * Returns the BarbershopDao for barbershop listings and search.
     * @return BarbershopDao instance
     */
    public abstract BarbershopDao barbershopDao();

    /**
     * Returns the ServiceDao for services offered by barbershops.
     * @return ServiceDao instance
     */
    public abstract ServiceDao serviceDao();

    /**
     * Returns the BookingDao for appointment management.
     * @return BookingDao instance
     */
    public abstract BookingDao bookingDao();

    /**
     * Returns the AvailabilitySlotDao for time slot management.
     * @return AvailabilitySlotDao instance
     */
    public abstract AvailabilitySlotDao availabilitySlotDao();

    /**
     * Returns the ReviewDao for user reviews and ratings.
     * @return ReviewDao instance
     */
    public abstract ReviewDao reviewDao();

    /**
     * Returns the FavoriteDao for managing user favorites.
     * @return FavoriteDao instance
     */
    public abstract FavoriteDao favoriteDao();

    /**
     * Returns the singleton AppDatabase instance using double-checked locking.
     * 
     * <p>Thread-safe singleton pattern ensures only one database instance exists.
     * Uses application context to prevent memory leaks from activity contexts.</p>
     * 
     * @param context Application or activity context (converted to application context internally)
     * @return AppDatabase singleton instance
     */
    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (LOCK) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        AppDatabase.class,
                        DATABASE_NAME
                    )
                    .addCallback(seedDatabaseCallback)
                    .build();
                }
            }
        }
        return INSTANCE;
    }

    /**
     * Database callback for seed data initialization.
     * 
     * <p>onCreate() is called once when the database is first created.
     * Seed data implementation scheduled for T1.8.</p>
     */
    private static final RoomDatabase.Callback seedDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            // TODO: T1.8 - Implement seed data insertion here using AppExecutors.getInstance().diskIO()
            // Will populate initial data for barbershops, services, availability slots, and sample users
        }
    };
}
