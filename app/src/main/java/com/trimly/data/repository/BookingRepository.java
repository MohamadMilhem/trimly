package com.trimly.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import com.trimly.data.local.AppDatabase;
import com.trimly.data.local.dao.BarbershopDao;
import com.trimly.data.local.dao.BookingDao;
import com.trimly.data.local.dao.ScheduleOverrideDao;
import com.trimly.data.local.dao.ServiceDao;
import com.trimly.data.local.entity.BarbershopEntity;
import com.trimly.data.local.entity.BookingEntity;
import com.trimly.data.local.entity.ScheduleOverrideEntity;
import com.trimly.data.local.entity.ServiceEntity;
import com.trimly.util.AppExecutors;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class BookingRepository {

    private final BookingDao bookingDao;
    private final BarbershopDao barbershopDao;
    private final ServiceDao serviceDao;
    private final ScheduleOverrideDao scheduleOverrideDao;
    private final AppDatabase db;
    private final AppExecutors executors;
    private final BarbershopRepository barbershopRepository;

    public BookingRepository(Application application) {
        this.db = AppDatabase.getInstance(application);
        this.bookingDao = db.bookingDao();
        this.barbershopDao = db.barbershopDao();
        this.serviceDao = db.serviceDao();
        this.scheduleOverrideDao = db.scheduleOverrideDao();
        this.executors = AppExecutors.getInstance();
        this.barbershopRepository = new BarbershopRepository(application);
    }
    
    public LiveData<List<BookingEntity>> getBookingsByUserId(long userId) {
        return bookingDao.getByClientId(userId);
    }

    public LiveData<List<BookingEntity>> getBookingsByOwnerId(long ownerId) {
        MediatorLiveData<List<BookingEntity>> result = new MediatorLiveData<>();
        LiveData<List<BarbershopEntity>> shopsLiveData = barbershopRepository.getByOwnerId(ownerId);
        final LiveData<List<BookingEntity>>[] currentBookingsSource = new LiveData[1];

        result.addSource(shopsLiveData, shops -> {
            if (shops == null || shops.isEmpty()) {
                if (currentBookingsSource[0] != null) {
                    result.removeSource(currentBookingsSource[0]);
                    currentBookingsSource[0] = null;
                }
                result.setValue(new ArrayList<>());
                return;
            }

            List<Long> shopIds = new ArrayList<>();
            for (BarbershopEntity shop : shops) {
                shopIds.add(shop.getId());
            }

            LiveData<List<BookingEntity>> bookingsLiveData = bookingDao.getByBarbershopIds(shopIds);
            if (currentBookingsSource[0] != null) {
                result.removeSource(currentBookingsSource[0]);
            }
            currentBookingsSource[0] = bookingsLiveData;
            result.addSource(bookingsLiveData, result::setValue);
        });

        return result;
    }
    
    /**
     * Creates a booking after validating against the dynamic schedule.
     *
     * <p>Validation sequence (all inside a transaction):</p>
     * <ol>
     *   <li>Service exists</li>
     *   <li>Barbershop exists and has schedule data</li>
     *   <li>Requested date is not a weekly day off</li>
     *   <li>Requested date is not a DAY_OFF override</li>
     *   <li>Requested time window falls within working hours (default or CUSTOM_HOURS override)</li>
     *   <li>No overlapping active booking exists for the same barbershop and time range</li>
     * </ol>
     */
    public void createBooking(BookingEntity booking) {
        db.runInTransaction(() -> {
            ServiceEntity service = serviceDao.getByIdSync(booking.getServiceId());
            if (service == null) {
                throw new IllegalStateException("Service not found: " + booking.getServiceId());
            }

            BarbershopEntity barbershop = barbershopDao.getByIdSync(booking.getBarbershopId());
            if (barbershop == null) {
                throw new IllegalStateException("Barbershop not found: " + booking.getBarbershopId());
            }

            long requestedStart = booking.getStartTime();
            long serviceDurationMs = service.getDurationMinutes() * 60L * 1000L;
            long requestedEnd = requestedStart + serviceDurationMs;

            Calendar dayCal = Calendar.getInstance();
            dayCal.setTimeInMillis(requestedStart);
            int dayOfWeek = dayCal.get(Calendar.DAY_OF_WEEK);

            if (isDayOff(barbershop.getWeeklyDaysOff(), dayOfWeek)) {
                throw new IllegalStateException("Cannot book on a day off");
            }

            SimpleDateFormat dateFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            String dateStr = dateFmt.format(dayCal.getTime());
            ScheduleOverrideEntity override = scheduleOverrideDao.getByBarbershopAndDate(
                    booking.getBarbershopId(), dateStr);

            if (override != null && "DAY_OFF".equals(override.getOverrideType())) {
                throw new IllegalStateException("Cannot book on a scheduled day off");
            }

            String openTime = barbershop.getDefaultOpenTime() != null
                    ? barbershop.getDefaultOpenTime() : "09:00";
            String closeTime = barbershop.getDefaultCloseTime() != null
                    ? barbershop.getDefaultCloseTime() : "18:00";

            if (override != null && "CUSTOM_HOURS".equals(override.getOverrideType())) {
                if (override.getCustomOpenTime() != null) openTime = override.getCustomOpenTime();
                if (override.getCustomCloseTime() != null) closeTime = override.getCustomCloseTime();
            }

            Calendar openCal = (Calendar) dayCal.clone();
            openCal.set(Calendar.HOUR_OF_DAY, parseHour(openTime));
            openCal.set(Calendar.MINUTE, parseMinute(openTime));
            openCal.set(Calendar.SECOND, 0);
            openCal.set(Calendar.MILLISECOND, 0);

            Calendar closeCal = (Calendar) dayCal.clone();
            closeCal.set(Calendar.HOUR_OF_DAY, parseHour(closeTime));
            closeCal.set(Calendar.MINUTE, parseMinute(closeTime));
            closeCal.set(Calendar.SECOND, 0);
            closeCal.set(Calendar.MILLISECOND, 0);

            if (requestedStart < openCal.getTimeInMillis() || requestedStart >= closeCal.getTimeInMillis()) {
                throw new IllegalStateException("Requested time is outside working hours");
            }

            Calendar dayStart = (Calendar) dayCal.clone();
            dayStart.set(Calendar.HOUR_OF_DAY, 0);
            dayStart.set(Calendar.MINUTE, 0);
            dayStart.set(Calendar.SECOND, 0);
            dayStart.set(Calendar.MILLISECOND, 0);
            Calendar nextDay = (Calendar) dayStart.clone();
            nextDay.add(Calendar.DAY_OF_MONTH, 1);

            List<BookingEntity> activeBookings = bookingDao.getActiveBookingsByBarbershopAndTimeRange(
                    booking.getBarbershopId(), dayStart.getTimeInMillis(), nextDay.getTimeInMillis());

            for (BookingEntity existing : activeBookings) {
                // Look up the service for the existing booking to get its actual duration
                ServiceEntity existingService = serviceDao.getByIdSync(existing.getServiceId());
                long existingDurationMs = (existingService != null ? existingService.getDurationMinutes() : 30) * 60L * 1000L;
                long existingEnd = existing.getStartTime() + existingDurationMs;

                // True time-range overlap check
                if (requestedStart < existingEnd && requestedEnd > existing.getStartTime()) {
                    throw new IllegalStateException("This time slot is already booked");
                }
            }

            bookingDao.insert(booking);
        });
    }
    
    /**
     * Updates booking status with state machine validation.
     * 
     * <p>Validates that the status transition follows the booking state machine:</p>
     * <ul>
     *   <li>PENDING → CONFIRMED only</li>
     *   <li>CONFIRMED → COMPLETED, CANCELLED, NO_SHOW</li>
     * </ul>
     * 
     * <p>Retrieves current booking status, validates transition, then updates if valid.</p>
     * 
     * @param bookingId The booking ID to update
     * @param newStatus The target status
     * @throws IllegalStateException if booking not found or transition is invalid
     */
    public void updateStatus(long bookingId, String newStatus) {
        BookingEntity booking = bookingDao.getByIdSync(bookingId);
        if (booking == null) {
            throw new IllegalStateException("Booking not found: " + bookingId);
        }
        
        validateStateTransition(booking.getStatus(), newStatus);
        bookingDao.updateStatus(bookingId, newStatus);
    }
    
    public void cancelBooking(long bookingId) {
        BookingEntity booking = bookingDao.getByIdSync(bookingId);
        if (booking == null) {
            throw new IllegalStateException("Booking not found: " + bookingId);
        }
        bookingDao.updateStatus(bookingId, "CANCELLED");
    }
    
    static void validateStateTransition(String currentStatus, String newStatus) {
        if (currentStatus == null || newStatus == null) {
            throw new IllegalStateException("Status cannot be null");
        }
        
        boolean isValid = false;
        
        if ("PENDING".equals(currentStatus)) {
            isValid = "CONFIRMED".equals(newStatus);
        } else if ("CONFIRMED".equals(currentStatus)) {
            isValid = "COMPLETED".equals(newStatus) || 
                      "CANCELLED".equals(newStatus) || 
                      "NO_SHOW".equals(newStatus);
        }
        
        if (!isValid) {
            throw new IllegalStateException(
                "Invalid status transition: " + currentStatus + " → " + newStatus
            );
        }
    }

    private boolean isDayOff(String weeklyDaysOff, int dayOfWeek) {
        if (weeklyDaysOff == null || weeklyDaysOff.isEmpty()) return false;
        String dayStr = String.valueOf(dayOfWeek);
        for (String d : weeklyDaysOff.split(",")) {
            if (d.trim().equals(dayStr)) return true;
        }
        return false;
    }

    private int parseHour(String time) {
        try {
            return Integer.parseInt(time.split(":")[0]);
        } catch (Exception e) {
            return 9;
        }
    }

    private int parseMinute(String time) {
        try {
            return Integer.parseInt(time.split(":")[1]);
        } catch (Exception e) {
            return 0;
        }
    }
}
