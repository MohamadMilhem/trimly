package com.trimly.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.trimly.data.local.entity.BookingEntity;

import java.util.List;

@Dao
public interface BookingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(BookingEntity booking);

    @Update
    void update(BookingEntity booking);

    @Delete
    void delete(BookingEntity booking);

    @Query("SELECT * FROM bookings WHERE id = :id")
    LiveData<BookingEntity> getById(long id);

    @Query("SELECT * FROM bookings WHERE id = :id")
    BookingEntity getByIdSync(long id);

    @Query("SELECT * FROM bookings WHERE clientId = :clientId")
    LiveData<List<BookingEntity>> getByClientId(long clientId);

    @Query("SELECT * FROM bookings WHERE barbershopId = :barbershopId")
    LiveData<List<BookingEntity>> getByBarbershopId(long barbershopId);

    @Query("SELECT * FROM bookings WHERE status = :status")
    LiveData<List<BookingEntity>> getByStatus(String status);

    @Query("SELECT * FROM bookings")
    LiveData<List<BookingEntity>> getAll();

    @Query("UPDATE bookings SET status = :status WHERE id = :bookingId")
    void updateStatus(long bookingId, String status);

    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void createBookingWithSlotUpdate(BookingEntity booking);
}
