package com.trimly.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.trimly.data.Resource;
import com.trimly.data.local.AppDatabase;
import com.trimly.data.local.dao.BarbershopDao;
import com.trimly.data.local.dao.BookingDao;
import com.trimly.data.local.dao.ScheduleOverrideDao;
import com.trimly.data.local.dao.ServiceDao;
import com.trimly.data.local.entity.AvailabilitySlotEntity;
import com.trimly.data.local.entity.BarbershopEntity;
import com.trimly.data.local.entity.BookingEntity;
import com.trimly.data.local.entity.ScheduleOverrideEntity;
import com.trimly.data.local.entity.ServiceEntity;
import com.trimly.data.repository.BookingRepository;
import com.trimly.util.AppExecutors;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class BookingViewModel extends AndroidViewModel {

    private final BookingRepository bookingRepository;
    private final BarbershopDao barbershopDao;
    private final BookingDao bookingDao;
    private final ServiceDao serviceDao;
    private final ScheduleOverrideDao scheduleOverrideDao;
    private final AppExecutors executors;

    private final MutableLiveData<List<AvailabilitySlotEntity>> availableSlots;
    private final MutableLiveData<Resource<BookingEntity>> bookingResult;

    public BookingViewModel(Application application) {
        super(application);
        AppDatabase db = AppDatabase.getInstance(application);
        this.bookingRepository = new BookingRepository(application);
        this.barbershopDao = db.barbershopDao();
        this.bookingDao = db.bookingDao();
        this.serviceDao = db.serviceDao();
        this.scheduleOverrideDao = db.scheduleOverrideDao();
        this.executors = AppExecutors.getInstance();
        this.availableSlots = new MutableLiveData<>();
        this.bookingResult = new MutableLiveData<>();
    }

    public LiveData<List<AvailabilitySlotEntity>> getAvailableSlots() {
        return availableSlots;
    }

    public LiveData<Resource<BookingEntity>> getBookingResult() {
        return bookingResult;
    }

    public LiveData<List<BookingEntity>> getBookingsByUserId(long userId) {
        return bookingRepository.getBookingsByUserId(userId);
    }

    public LiveData<List<BookingEntity>> getBookingsByOwnerId(long ownerId) {
        return bookingRepository.getBookingsByOwnerId(ownerId);
    }

    /**
     * Generates time slots dynamically from barbershop defaults + schedule overrides,
     * then marks slots that overlap with existing active bookings as booked.
     */
    public void loadAvailableSlots(long barbershopId, long serviceId, long dateMillis) {
        executors.diskIO().execute(() -> {
            BarbershopEntity barbershop = barbershopDao.getByIdSync(barbershopId);
            if (barbershop == null) {
                availableSlots.postValue(new ArrayList<>());
                return;
            }

            ServiceEntity service = serviceDao.getByIdSync(serviceId);
            int serviceDurationMinutes = (service != null) ? service.getDurationMinutes() : 30;
            long serviceDurationMs = serviceDurationMinutes * 60L * 1000L;

            Calendar dayCal = Calendar.getInstance();
            dayCal.setTimeInMillis(dateMillis);
            dayCal.set(Calendar.HOUR_OF_DAY, 0);
            dayCal.set(Calendar.MINUTE, 0);
            dayCal.set(Calendar.SECOND, 0);
            dayCal.set(Calendar.MILLISECOND, 0);

            int dayOfWeek = dayCal.get(Calendar.DAY_OF_WEEK);

            if (isDayOff(barbershop.getWeeklyDaysOff(), dayOfWeek)) {
                availableSlots.postValue(new ArrayList<>());
                return;
            }

            SimpleDateFormat dateFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            String dateStr = dateFmt.format(dayCal.getTime());
            ScheduleOverrideEntity override = scheduleOverrideDao.getByBarbershopAndDate(
                    barbershopId, dateStr);

            if (override != null && "DAY_OFF".equals(override.getOverrideType())) {
                availableSlots.postValue(new ArrayList<>());
                return;
            }

            String openTime = barbershop.getDefaultOpenTime() != null
                    ? barbershop.getDefaultOpenTime() : "09:00";
            String closeTime = barbershop.getDefaultCloseTime() != null
                    ? barbershop.getDefaultCloseTime() : "18:00";
            int slotDuration = barbershop.getSlotDurationMinutes() > 0
                    ? barbershop.getSlotDurationMinutes() : 30;

            if (override != null && "CUSTOM_HOURS".equals(override.getOverrideType())) {
                if (override.getCustomOpenTime() != null) openTime = override.getCustomOpenTime();
                if (override.getCustomCloseTime() != null) closeTime = override.getCustomCloseTime();
                if (override.getCustomSlotDuration() != null && override.getCustomSlotDuration() > 0) {
                    slotDuration = override.getCustomSlotDuration();
                }
            }

            int openHour = parseHour(openTime);
            int openMinute = parseMinute(openTime);
            int closeHour = parseHour(closeTime);
            int closeMinute = parseMinute(closeTime);

            Calendar slotStart = (Calendar) dayCal.clone();
            slotStart.set(Calendar.HOUR_OF_DAY, openHour);
            slotStart.set(Calendar.MINUTE, openMinute);

            Calendar dayEnd = (Calendar) dayCal.clone();
            dayEnd.set(Calendar.HOUR_OF_DAY, closeHour);
            dayEnd.set(Calendar.MINUTE, closeMinute);

            long dayStartMillis = dayCal.getTimeInMillis();
            Calendar nextDay = (Calendar) dayCal.clone();
            nextDay.add(Calendar.DAY_OF_MONTH, 1);
            long dayEndMillis = nextDay.getTimeInMillis();
            long closeMillis = dayEnd.getTimeInMillis();

            List<BookingEntity> activeBookings = bookingDao.getActiveBookingsByBarbershopAndTimeRange(
                    barbershopId, dayStartMillis, dayEndMillis);

            List<AvailabilitySlotEntity> slots = new ArrayList<>();
            long slotDurationMillis = slotDuration * 60L * 1000L;
            long idCounter = 1;

            while (slotStart.getTimeInMillis() + slotDurationMillis <= closeMillis) {
                long startMs = slotStart.getTimeInMillis();
                long endMs = startMs + slotDurationMillis;

                boolean isBooked = false;
                for (BookingEntity b : activeBookings) {
                    ServiceEntity bookedService = serviceDao.getByIdSync(b.getServiceId());
                    long bookedDurationMs = (bookedService != null ? bookedService.getDurationMinutes() : 30) * 60L * 1000L;
                    long bookedEnd = b.getStartTime() + bookedDurationMs;
                    if (startMs < bookedEnd && endMs > b.getStartTime()) {
                        isBooked = true;
                        break;
                    }
                }

                AvailabilitySlotEntity slot = new AvailabilitySlotEntity(
                        idCounter++, barbershopId, startMs, endMs, isBooked);
                slots.add(slot);

                slotStart.add(Calendar.MINUTE, slotDuration);
            }

            availableSlots.postValue(slots);
        });
    }

    public void createBooking(BookingEntity booking) {
        bookingResult.setValue(Resource.loading(null));

        executors.diskIO().execute(() -> {
            try {
                bookingRepository.createBooking(booking);
                bookingResult.postValue(Resource.success(booking));
            } catch (IllegalStateException e) {
                bookingResult.postValue(Resource.error(e.getMessage(), null));
            } catch (Exception e) {
                bookingResult.postValue(Resource.error("Booking creation failed: " + e.getMessage(), null));
            }
        });
    }

    public void cancelBooking(long bookingId) {
        bookingResult.setValue(Resource.loading(null));

        executors.diskIO().execute(() -> {
            try {
                bookingRepository.cancelBooking(bookingId);
                BookingEntity cancelledBooking = new BookingEntity();
                cancelledBooking.setId(bookingId);
                bookingResult.postValue(Resource.success(cancelledBooking));
            } catch (IllegalStateException e) {
                bookingResult.postValue(Resource.error(e.getMessage(), null));
            } catch (Exception e) {
                bookingResult.postValue(Resource.error("Booking cancellation failed: " + e.getMessage(), null));
            }
        });
    }

    public void updateBookingStatus(long bookingId, String newStatus) {
        bookingResult.setValue(Resource.loading(null));

        executors.diskIO().execute(() -> {
            try {
                bookingRepository.updateStatus(bookingId, newStatus);
                BookingEntity updatedBooking = new BookingEntity();
                updatedBooking.setId(bookingId);
                updatedBooking.setStatus(newStatus);
                bookingResult.postValue(Resource.success(updatedBooking));
            } catch (IllegalStateException e) {
                bookingResult.postValue(Resource.error(e.getMessage(), null));
            } catch (Exception e) {
                bookingResult.postValue(Resource.error("Booking status update failed: " + e.getMessage(), null));
            }
        });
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
