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
import com.trimly.data.local.dao.ScheduleOverrideDao;
import com.trimly.data.local.dao.ServiceDao;
import com.trimly.data.local.dao.UserDao;
import com.trimly.data.local.entity.AvailabilitySlotEntity;
import com.trimly.data.local.entity.BarbershopEntity;
import com.trimly.data.local.entity.BookingEntity;
import com.trimly.data.local.entity.FavoriteEntity;
import com.trimly.data.local.entity.ProfileEntity;
import com.trimly.data.local.entity.ReviewEntity;
import com.trimly.data.local.entity.ScheduleOverrideEntity;
import com.trimly.data.local.entity.ServiceEntity;
import com.trimly.data.local.entity.UserEntity;
import com.trimly.util.AppExecutors;

import at.favre.lib.crypto.bcrypt.BCrypt;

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
        FavoriteEntity.class,
        ScheduleOverrideEntity.class
    },
    version = 3,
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

    public abstract ScheduleOverrideDao scheduleOverrideDao();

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
                    .addCallback(new SeedDatabaseCallback(context))
                    .fallbackToDestructiveMigration()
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
     * Populates demo data: 2 users, 2 profiles, 5 barbershops, 15+ services, 
     * 20+ availability slots, sample bookings, reviews, and favorites.</p>
     */
    private static class SeedDatabaseCallback extends RoomDatabase.Callback {
        private final Context context;
        
        SeedDatabaseCallback(Context context) {
            this.context = context.getApplicationContext();
        }
        
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            
            AppExecutors.getInstance().diskIO().execute(() -> {
                AppDatabase database = AppDatabase.getInstance(context);
                
                // Hash passwords with BCrypt (cost factor 12)
                String passwordHash = BCrypt.withDefaults()
                    .hashToString(12, "password123".toCharArray());
                
                long now = System.currentTimeMillis();
                long oneDay = 24 * 60 * 60 * 1000L;
                long oneHour = 60 * 60 * 1000L;
                
                // 1. Insert Users (1 owner + 5 customers)
                UserEntity customer1 = new UserEntity(0, "customer@trimly.com", 
                    passwordHash, "CUSTOMER", now);
                UserEntity customer2 = new UserEntity(0, "sara@trimly.com", 
                    passwordHash, "CUSTOMER", now - 5 * oneDay);
                UserEntity customer3 = new UserEntity(0, "omar@trimly.com", 
                    passwordHash, "CUSTOMER", now - 10 * oneDay);
                UserEntity customer4 = new UserEntity(0, "layla@trimly.com", 
                    passwordHash, "CUSTOMER", now - 3 * oneDay);
                UserEntity customer5 = new UserEntity(0, "khaled@trimly.com", 
                    passwordHash, "CUSTOMER", now - 7 * oneDay);
                UserEntity owner = new UserEntity(0, "owner@trimly.com", 
                    passwordHash, "BARBER_OWNER", now);
                
                long customer1Id = database.userDao().insert(customer1);
                long customer2Id = database.userDao().insert(customer2);
                long customer3Id = database.userDao().insert(customer3);
                long customer4Id = database.userDao().insert(customer4);
                long customer5Id = database.userDao().insert(customer5);
                long ownerId = database.userDao().insert(owner);
                
                // 2. Insert Profiles
                database.profileDao().insert(new ProfileEntity(0, customer1Id, 
                    "محمد العميل", "0599123456", null));
                database.profileDao().insert(new ProfileEntity(0, customer2Id, 
                    "سارة أحمد", "0599234567", null));
                database.profileDao().insert(new ProfileEntity(0, customer3Id, 
                    "عمر خالد", "0599345678", null));
                database.profileDao().insert(new ProfileEntity(0, customer4Id, 
                    "ليلى محمود", "0599456789", null));
                database.profileDao().insert(new ProfileEntity(0, customer5Id, 
                    "خالد يوسف", "0599567890", null));
                database.profileDao().insert(new ProfileEntity(0, ownerId, 
                    "أحمد الحلاق", "0598765432", null));
                
                // 3. Insert Barbershops (5 shops)
                BarbershopEntity shop1 = new BarbershopEntity(0, ownerId, "صالون الأناقة",
                    "صالون عصري متخصص في قصات الشعر الكلاسيكية والحديثة",
                    "رام الله - البيرة، شارع ركب", 31.9, 35.2, 4.5f, "https://example.com/shop1.jpg", now);
                BarbershopEntity shop2 = new BarbershopEntity(0, ownerId, "حلاق الملوك",
                    "خدمات حلاقة فاخرة للرجال مع أفضل الحلاقين المحترفين",
                    "نابلس - المدينة القديمة", 32.2, 35.3, 4.7f, "https://example.com/shop2.jpg", now);
                BarbershopEntity shop3 = new BarbershopEntity(0, ownerId, "الماسة للحلاقة",
                    "صالون متكامل يقدم خدمات الحلاقة والعناية بالشعر واللحية",
                    "الخليل - باب الزاوية", 31.5, 35.1, 4.3f, "https://example.com/shop3.jpg", now);
                BarbershopEntity shop4 = new BarbershopEntity(0, ownerId, "قمة الجمال",
                    "صالون راقي مع أحدث التقنيات في قص وتصفيف الشعر",
                    "بيت لحم - شارع المهد", 31.7, 35.2, 4.6f, "https://example.com/shop4.jpg", now);
                BarbershopEntity shop5 = new BarbershopEntity(0, ownerId, "النخبة للرجال",
                    "صالون حلاقة رجالي مع خدمات العناية الشخصية والحمام المغربي",
                    "جنين - وسط البلد", 32.5, 35.3, 4.4f, "https://example.com/shop5.jpg", now);
                
                shop1.setDefaultOpenTime("09:00");
                shop1.setDefaultCloseTime("18:00");
                shop1.setSlotDurationMinutes(30);
                shop1.setWeeklyDaysOff("6");
                
                shop2.setDefaultOpenTime("10:00");
                shop2.setDefaultCloseTime("20:00");
                shop2.setSlotDurationMinutes(45);
                
                shop3.setSlotDurationMinutes(60);
                shop3.setWeeklyDaysOff("6,7");
                
                shop4.setDefaultOpenTime("08:00");
                shop4.setDefaultCloseTime("16:00");
                
                shop5.setDefaultOpenTime("10:00");
                shop5.setDefaultCloseTime("22:00");
                shop5.setSlotDurationMinutes(60);
                shop5.setWeeklyDaysOff("6");
                
                long shop1Id = database.barbershopDao().insert(shop1);
                long shop2Id = database.barbershopDao().insert(shop2);
                long shop3Id = database.barbershopDao().insert(shop3);
                long shop4Id = database.barbershopDao().insert(shop4);
                long shop5Id = database.barbershopDao().insert(shop5);
                
                // 4. Insert Services (15+ services, ~3 per shop)
                // Shop 1 services
                ServiceEntity service1 = new ServiceEntity(0, shop1Id, "قص شعر كلاسيكي",
                    "قصة شعر تقليدية مع تشذيب دقيق", 50.0, 30);
                ServiceEntity service2 = new ServiceEntity(0, shop1Id, "حلاقة ذقن",
                    "حلاقة ذقن نظيفة باستخدام الموس التقليدي", 25.0, 15);
                ServiceEntity service3 = new ServiceEntity(0, shop1Id, "تشذيب لحية",
                    "تشذيب وتهذيب اللحية حسب الطلب", 30.0, 20);
                
                // Shop 2 services
                ServiceEntity service4 = new ServiceEntity(0, shop2Id, "قصة شعر عصرية",
                    "قصات شعر حديثة ومواكبة للموضة", 60.0, 40);
                ServiceEntity service5 = new ServiceEntity(0, shop2Id, "صبغة شعر",
                    "صبغ الشعر بألوان طبيعية أو عصرية", 120.0, 60);
                ServiceEntity service6 = new ServiceEntity(0, shop2Id, "تصفيف شعر",
                    "تصفيف الشعر للمناسبات الخاصة", 40.0, 30);
                
                // Shop 3 services
                ServiceEntity service7 = new ServiceEntity(0, shop3Id, "قص شعر وحلاقة ذقن",
                    "باكج متكامل يشمل قص الشعر وحلاقة الذقن", 70.0, 45);
                ServiceEntity service8 = new ServiceEntity(0, shop3Id, "تشذيب شارب",
                    "تشذيب الشارب بدقة واحترافية", 15.0, 10);
                ServiceEntity service9 = new ServiceEntity(0, shop3Id, "ماسك للشعر",
                    "علاج وتقوية الشعر بالماسكات الطبيعية", 45.0, 30);
                
                // Shop 4 services
                ServiceEntity service10 = new ServiceEntity(0, shop4Id, "قص شعر أطفال",
                    "قص شعر مخصص للأطفال في جو مريح", 35.0, 25);
                ServiceEntity service11 = new ServiceEntity(0, shop4Id, "تمليس شعر",
                    "فرد وتمليس الشعر باستخدام تقنيات حديثة", 100.0, 90);
                ServiceEntity service12 = new ServiceEntity(0, shop4Id, "حمام كريم",
                    "حمام كريم للعناية بالشعر وترطيبه", 35.0, 30);
                
                // Shop 5 services
                ServiceEntity service13 = new ServiceEntity(0, shop5Id, "حمام مغربي",
                    "حمام مغربي كامل مع تقشير وتدليك", 150.0, 120);
                ServiceEntity service14 = new ServiceEntity(0, shop5Id, "قص شعر VIP",
                    "قصة شعر فاخرة مع خدمة مميزة", 80.0, 50);
                ServiceEntity service15 = new ServiceEntity(0, shop5Id, "عناية باللحية",
                    "عناية شاملة باللحية تشمل تشذيب وترطيب وتصفيف", 55.0, 35);
                
                long service1Id = database.serviceDao().insert(service1);
                long service2Id = database.serviceDao().insert(service2);
                long service3Id = database.serviceDao().insert(service3);
                long service4Id = database.serviceDao().insert(service4);
                long service5Id = database.serviceDao().insert(service5);
                long service6Id = database.serviceDao().insert(service6);
                long service7Id = database.serviceDao().insert(service7);
                long service8Id = database.serviceDao().insert(service8);
                long service9Id = database.serviceDao().insert(service9);
                long service10Id = database.serviceDao().insert(service10);
                long service11Id = database.serviceDao().insert(service11);
                long service12Id = database.serviceDao().insert(service12);
                long service13Id = database.serviceDao().insert(service13);
                long service14Id = database.serviceDao().insert(service14);
                long service15Id = database.serviceDao().insert(service15);
                
                // 5. Insert Availability Slots (20+ slots, ~4 per shop)
                // Shop 1 slots (tomorrow, different times)
                long tomorrow = now + oneDay;
                AvailabilitySlotEntity slot1 = new AvailabilitySlotEntity(0, shop1Id, 
                    tomorrow + (9 * oneHour), tomorrow + (10 * oneHour), false);
                AvailabilitySlotEntity slot2 = new AvailabilitySlotEntity(0, shop1Id,
                    tomorrow + (11 * oneHour), tomorrow + (12 * oneHour), false);
                AvailabilitySlotEntity slot3 = new AvailabilitySlotEntity(0, shop1Id,
                    tomorrow + (14 * oneHour), tomorrow + (15 * oneHour), true);
                AvailabilitySlotEntity slot4 = new AvailabilitySlotEntity(0, shop1Id,
                    tomorrow + (16 * oneHour), tomorrow + (17 * oneHour), false);
                
                // Shop 2 slots
                AvailabilitySlotEntity slot5 = new AvailabilitySlotEntity(0, shop2Id,
                    tomorrow + (10 * oneHour), tomorrow + (11 * oneHour), false);
                AvailabilitySlotEntity slot6 = new AvailabilitySlotEntity(0, shop2Id,
                    tomorrow + (13 * oneHour), tomorrow + (14 * oneHour), true);
                AvailabilitySlotEntity slot7 = new AvailabilitySlotEntity(0, shop2Id,
                    tomorrow + (15 * oneHour), tomorrow + (16 * oneHour), false);
                AvailabilitySlotEntity slot8 = new AvailabilitySlotEntity(0, shop2Id,
                    tomorrow + (17 * oneHour), tomorrow + (18 * oneHour), false);
                
                // Shop 3 slots (day after tomorrow)
                long dayAfterTomorrow = now + (2 * oneDay);
                AvailabilitySlotEntity slot9 = new AvailabilitySlotEntity(0, shop3Id,
                    dayAfterTomorrow + (9 * oneHour), dayAfterTomorrow + (10 * oneHour), false);
                AvailabilitySlotEntity slot10 = new AvailabilitySlotEntity(0, shop3Id,
                    dayAfterTomorrow + (12 * oneHour), dayAfterTomorrow + (13 * oneHour), false);
                AvailabilitySlotEntity slot11 = new AvailabilitySlotEntity(0, shop3Id,
                    dayAfterTomorrow + (14 * oneHour), dayAfterTomorrow + (15 * oneHour), false);
                AvailabilitySlotEntity slot12 = new AvailabilitySlotEntity(0, shop3Id,
                    dayAfterTomorrow + (16 * oneHour), dayAfterTomorrow + (17 * oneHour), true);
                
                // Shop 4 slots
                AvailabilitySlotEntity slot13 = new AvailabilitySlotEntity(0, shop4Id,
                    tomorrow + (8 * oneHour), tomorrow + (9 * oneHour), false);
                AvailabilitySlotEntity slot14 = new AvailabilitySlotEntity(0, shop4Id,
                    tomorrow + (10 * oneHour), tomorrow + (11 * oneHour), false);
                AvailabilitySlotEntity slot15 = new AvailabilitySlotEntity(0, shop4Id,
                    tomorrow + (13 * oneHour), tomorrow + (14 * oneHour), false);
                AvailabilitySlotEntity slot16 = new AvailabilitySlotEntity(0, shop4Id,
                    tomorrow + (15 * oneHour), tomorrow + (16 * oneHour), false);
                
                // Shop 5 slots
                AvailabilitySlotEntity slot17 = new AvailabilitySlotEntity(0, shop5Id,
                    dayAfterTomorrow + (10 * oneHour), dayAfterTomorrow + (12 * oneHour), false);
                AvailabilitySlotEntity slot18 = new AvailabilitySlotEntity(0, shop5Id,
                    dayAfterTomorrow + (13 * oneHour), dayAfterTomorrow + (15 * oneHour), false);
                AvailabilitySlotEntity slot19 = new AvailabilitySlotEntity(0, shop5Id,
                    dayAfterTomorrow + (15 * oneHour), dayAfterTomorrow + (17 * oneHour), false);
                AvailabilitySlotEntity slot20 = new AvailabilitySlotEntity(0, shop5Id,
                    dayAfterTomorrow + (17 * oneHour), dayAfterTomorrow + (19 * oneHour), false);
                
                long slot1Id = database.availabilitySlotDao().insert(slot1);
                long slot2Id = database.availabilitySlotDao().insert(slot2);
                long slot3Id = database.availabilitySlotDao().insert(slot3);
                long slot4Id = database.availabilitySlotDao().insert(slot4);
                long slot5Id = database.availabilitySlotDao().insert(slot5);
                long slot6Id = database.availabilitySlotDao().insert(slot6);
                long slot7Id = database.availabilitySlotDao().insert(slot7);
                long slot8Id = database.availabilitySlotDao().insert(slot8);
                long slot9Id = database.availabilitySlotDao().insert(slot9);
                long slot10Id = database.availabilitySlotDao().insert(slot10);
                long slot11Id = database.availabilitySlotDao().insert(slot11);
                long slot12Id = database.availabilitySlotDao().insert(slot12);
                long slot13Id = database.availabilitySlotDao().insert(slot13);
                long slot14Id = database.availabilitySlotDao().insert(slot14);
                long slot15Id = database.availabilitySlotDao().insert(slot15);
                long slot16Id = database.availabilitySlotDao().insert(slot16);
                long slot17Id = database.availabilitySlotDao().insert(slot17);
                long slot18Id = database.availabilitySlotDao().insert(slot18);
                long slot19Id = database.availabilitySlotDao().insert(slot19);
                long slot20Id = database.availabilitySlotDao().insert(slot20);
                
                // 6. Insert Bookings (varied statuses, multiple customers)
                long weekAgo = now - (7 * oneDay);
                long twoDaysAgo = now - (2 * oneDay);
                long threeDaysAgo = now - (3 * oneDay);
                long fiveDaysAgo = now - (5 * oneDay);
                
                // Customer 1 bookings
                BookingEntity booking1 = new BookingEntity(0, customer1Id, shop1Id, service1Id,
                    tomorrow + (9 * oneHour), "CONFIRMED", now);
                BookingEntity booking2 = new BookingEntity(0, customer1Id, shop2Id, service4Id,
                    tomorrow + (13 * oneHour), "PENDING", now);
                BookingEntity booking3 = new BookingEntity(0, customer1Id, shop1Id, service2Id,
                    now - (3 * oneDay) + (10 * oneHour), "COMPLETED", fiveDaysAgo);
                BookingEntity booking4 = new BookingEntity(0, customer1Id, shop3Id, service7Id,
                    now - (10 * oneDay) + (12 * oneHour), "COMPLETED", now - 12 * oneDay);
                
                // Customer 2 bookings
                BookingEntity booking5 = new BookingEntity(0, customer2Id, shop1Id, service3Id,
                    tomorrow + (11 * oneHour), "CONFIRMED", now);
                BookingEntity booking6 = new BookingEntity(0, customer2Id, shop4Id, service10Id,
                    dayAfterTomorrow + (8 * oneHour), "PENDING", now);
                BookingEntity booking7 = new BookingEntity(0, customer2Id, shop2Id, service5Id,
                    now - (5 * oneDay) + (14 * oneHour), "COMPLETED", now - 7 * oneDay);
                
                // Customer 3 bookings
                BookingEntity booking8 = new BookingEntity(0, customer3Id, shop5Id, service13Id,
                    dayAfterTomorrow + (10 * oneHour), "CONFIRMED", now);
                BookingEntity booking9 = new BookingEntity(0, customer3Id, shop3Id, service9Id,
                    now - oneDay + (15 * oneHour), "COMPLETED", threeDaysAgo);
                BookingEntity booking10 = new BookingEntity(0, customer3Id, shop1Id, service1Id,
                    now - (6 * oneDay) + (9 * oneHour), "CANCELLED", now - 8 * oneDay);
                
                // Customer 4 bookings
                BookingEntity booking11 = new BookingEntity(0, customer4Id, shop4Id, service11Id,
                    tomorrow + (10 * oneHour), "PENDING", now);
                BookingEntity booking12 = new BookingEntity(0, customer4Id, shop5Id, service14Id,
                    now - (2 * oneDay) + (16 * oneHour), "COMPLETED", fiveDaysAgo);
                
                // Customer 5 bookings
                BookingEntity booking13 = new BookingEntity(0, customer5Id, shop2Id, service6Id,
                    dayAfterTomorrow + (15 * oneHour), "CONFIRMED", now);
                BookingEntity booking14 = new BookingEntity(0, customer5Id, shop1Id, service2Id,
                    now - (4 * oneDay) + (14 * oneHour), "COMPLETED", now - 6 * oneDay);
                BookingEntity booking15 = new BookingEntity(0, customer5Id, shop3Id, service8Id,
                    now - (8 * oneDay) + (11 * oneHour), "CANCELLED", now - 10 * oneDay);
                
                long booking1Id = database.bookingDao().insert(booking1);
                long booking2Id = database.bookingDao().insert(booking2);
                long booking3Id = database.bookingDao().insert(booking3);
                long booking4Id = database.bookingDao().insert(booking4);
                long booking5Id = database.bookingDao().insert(booking5);
                long booking6Id = database.bookingDao().insert(booking6);
                long booking7Id = database.bookingDao().insert(booking7);
                long booking8Id = database.bookingDao().insert(booking8);
                long booking9Id = database.bookingDao().insert(booking9);
                long booking10Id = database.bookingDao().insert(booking10);
                long booking11Id = database.bookingDao().insert(booking11);
                long booking12Id = database.bookingDao().insert(booking12);
                long booking13Id = database.bookingDao().insert(booking13);
                long booking14Id = database.bookingDao().insert(booking14);
                long booking15Id = database.bookingDao().insert(booking15);
                
                // 7. Insert Reviews (8 reviews from multiple customers on completed bookings)
                database.reviewDao().insert(new ReviewEntity(0, customer1Id, shop1Id, booking3Id,
                    5, "خدمة ممتازة والحلاق محترف جداً، أنصح بالزيارة", threeDaysAgo));
                database.reviewDao().insert(new ReviewEntity(0, customer1Id, shop3Id, booking4Id,
                    4, "مكان نظيف وأسعار معقولة لكن الانتظار طويل شوي", now - 9 * oneDay));
                database.reviewDao().insert(new ReviewEntity(0, customer2Id, shop2Id, booking7Id,
                    5, "أفضل صبغة شعر عملتها! النتيجة مبهرة والألوان طبيعية", fiveDaysAgo));
                database.reviewDao().insert(new ReviewEntity(0, customer3Id, shop3Id, booking9Id,
                    3, "الخدمة جيدة بشكل عام لكن الماسك ما كان كافي للشعر الطويل", twoDaysAgo));
                database.reviewDao().insert(new ReviewEntity(0, customer3Id, shop1Id, booking10Id,
                    4, "قصة شعر ممتازة وسعر منافس، بس المكان صغير شوي", now - 5 * oneDay));
                database.reviewDao().insert(new ReviewEntity(0, customer4Id, shop5Id, booking12Id,
                    5, "تجربة VIP فعلاً! الخدمة والضيافة والنتيجة كلهم عالمستوى", threeDaysAgo));
                database.reviewDao().insert(new ReviewEntity(0, customer5Id, shop1Id, booking14Id,
                    4, "حلاقة ذقن نظيفة جداً ودقيقة، الحلاق شاطر", now - 3 * oneDay));
                database.reviewDao().insert(new ReviewEntity(0, customer5Id, shop2Id, booking13Id,
                    5, "أفضل صالون في المنطقة بدون منافس", now));
                
                // 8. Insert Favorites (multiple customers, multiple shops)
                database.favoriteDao().insert(new FavoriteEntity(0, customer1Id, shop1Id, now));
                database.favoriteDao().insert(new FavoriteEntity(0, customer1Id, shop2Id, now));
                database.favoriteDao().insert(new FavoriteEntity(0, customer1Id, shop5Id, now));
                database.favoriteDao().insert(new FavoriteEntity(0, customer2Id, shop2Id, now));
                database.favoriteDao().insert(new FavoriteEntity(0, customer2Id, shop4Id, now));
                database.favoriteDao().insert(new FavoriteEntity(0, customer3Id, shop1Id, now));
                database.favoriteDao().insert(new FavoriteEntity(0, customer3Id, shop3Id, now));
                database.favoriteDao().insert(new FavoriteEntity(0, customer3Id, shop5Id, now));
                database.favoriteDao().insert(new FavoriteEntity(0, customer4Id, shop4Id, now));
                database.favoriteDao().insert(new FavoriteEntity(0, customer4Id, shop5Id, now));
                database.favoriteDao().insert(new FavoriteEntity(0, customer5Id, shop1Id, now));
                database.favoriteDao().insert(new FavoriteEntity(0, customer5Id, shop2Id, now));
            });
        }
    }
}
