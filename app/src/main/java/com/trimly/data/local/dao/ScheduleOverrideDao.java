package com.trimly.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.trimly.data.local.entity.ScheduleOverrideEntity;

import java.util.List;

@Dao
public interface ScheduleOverrideDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(ScheduleOverrideEntity override);

    @Update
    void update(ScheduleOverrideEntity override);

    @Delete
    void delete(ScheduleOverrideEntity override);

    @Query("DELETE FROM schedule_overrides WHERE id = :id")
    void deleteById(long id);

    @Query("SELECT * FROM schedule_overrides WHERE barbershopId = :barbershopId ORDER BY date ASC")
    LiveData<List<ScheduleOverrideEntity>> getByBarbershopId(long barbershopId);

    @Query("SELECT * FROM schedule_overrides WHERE barbershopId = :barbershopId AND date = :date LIMIT 1")
    ScheduleOverrideEntity getByBarbershopAndDate(long barbershopId, String date);

    @Query("SELECT * FROM schedule_overrides WHERE barbershopId = :barbershopId AND date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    List<ScheduleOverrideEntity> getByBarbershopAndDateRange(long barbershopId, String startDate, String endDate);
}
