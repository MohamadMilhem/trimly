package com.trimly.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.trimly.data.local.entity.ReviewEntity;
import com.trimly.data.local.entity.ReviewWithProfile;

import java.util.List;

@Dao
public interface ReviewDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(ReviewEntity review);

    @Update
    void update(ReviewEntity review);

    @Delete
    void delete(ReviewEntity review);

    @Query("SELECT * FROM reviews WHERE id = :id")
    LiveData<ReviewEntity> getById(long id);

    @Query("SELECT * FROM reviews WHERE userId = :userId")
    LiveData<List<ReviewEntity>> getByUserId(long userId);

    @Query("SELECT * FROM reviews WHERE barbershopId = :barbershopId")
    LiveData<List<ReviewEntity>> getByBarbershopId(long barbershopId);

    @Query("SELECT * FROM reviews WHERE bookingId = :bookingId")
    LiveData<ReviewEntity> getByBookingId(long bookingId);

    @Query("SELECT * FROM reviews")
    LiveData<List<ReviewEntity>> getAll();

    @Query("SELECT AVG(rating) FROM reviews WHERE barbershopId = :barbershopId")
    LiveData<Float> getAverageRating(long barbershopId);

    @Query("SELECT r.*, p.displayName FROM reviews r LEFT JOIN profiles p ON r.userId = p.userId WHERE r.barbershopId = :barbershopId")
    LiveData<List<ReviewWithProfile>> getByBarbershopIdWithProfile(long barbershopId);

    @Query("SELECT * FROM reviews WHERE barbershopId = :barbershopId")
    List<ReviewEntity> getByBarbershopIdSync(long barbershopId);
}
