package com.trimly.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.trimly.data.local.entity.AvailabilitySlotEntity;

import java.util.List;

@Dao
public interface AvailabilitySlotDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(AvailabilitySlotEntity slot);

    @Update
    void update(AvailabilitySlotEntity slot);

    @Delete
    void delete(AvailabilitySlotEntity slot);

    @Query("SELECT * FROM availability_slots WHERE id = :id")
    LiveData<AvailabilitySlotEntity> getById(long id);

    @Query("SELECT * FROM availability_slots WHERE id = :id")
    AvailabilitySlotEntity getByIdSync(long id);

    @Query("SELECT * FROM availability_slots WHERE barbershopId = :barbershopId AND startTime = :startTime LIMIT 1")
    AvailabilitySlotEntity findByBarbershopAndTime(long barbershopId, long startTime);

    @Query("SELECT * FROM availability_slots WHERE barbershopId = :barbershopId AND startTime <= :startTime AND endTime >= :endTime AND isBooked = 0 ORDER BY startTime ASC LIMIT 1")
    AvailabilitySlotEntity findContainingAvailableSlot(long barbershopId, long startTime, long endTime);

    @Query("SELECT * FROM availability_slots WHERE barbershopId = :barbershopId")
    LiveData<List<AvailabilitySlotEntity>> getByBarbershopId(long barbershopId);

    @Query("SELECT * FROM availability_slots WHERE barbershopId = :barbershopId AND isBooked = :isBooked")
    LiveData<List<AvailabilitySlotEntity>> getAvailableSlots(long barbershopId, boolean isBooked);

    @Query("SELECT * FROM availability_slots")
    LiveData<List<AvailabilitySlotEntity>> getAll();

    @Query("UPDATE availability_slots SET isBooked = :isBooked WHERE id = :id")
    void updateBookedStatus(long id, boolean isBooked);

    default void markAsBooked(long slotId) {
        updateBookedStatus(slotId, true);
    }

    default void markAsAvailable(long slotId) {
        updateBookedStatus(slotId, false);
    }
}
