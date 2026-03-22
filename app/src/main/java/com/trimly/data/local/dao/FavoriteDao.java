package com.trimly.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.trimly.data.local.entity.FavoriteEntity;

import java.util.List;

@Dao
public interface FavoriteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(FavoriteEntity favorite);

    @Delete
    void delete(FavoriteEntity favorite);

    @Query("SELECT * FROM favorites WHERE id = :id")
    LiveData<FavoriteEntity> getById(long id);

    @Query("SELECT * FROM favorites WHERE userId = :userId")
    LiveData<List<FavoriteEntity>> getByUserId(long userId);

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND barbershopId = :barbershopId)")
    LiveData<Boolean> isFavorite(long userId, long barbershopId);

    @Query("SELECT * FROM favorites")
    LiveData<List<FavoriteEntity>> getAll();

    @Query("DELETE FROM favorites WHERE userId = :userId AND barbershopId = :barbershopId")
    void deleteByUserIdAndBarbershopId(long userId, long barbershopId);
}
