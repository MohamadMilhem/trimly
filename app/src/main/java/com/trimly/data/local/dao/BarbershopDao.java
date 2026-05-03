package com.trimly.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.trimly.data.local.entity.BarbershopEntity;

import java.util.List;

@Dao
public interface BarbershopDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(BarbershopEntity barbershop);

    @Update
    void update(BarbershopEntity barbershop);

    @Delete
    void delete(BarbershopEntity barbershop);

    @Query("SELECT * FROM barbershops WHERE id = :id")
    LiveData<BarbershopEntity> getById(long id);

    @Query("SELECT * FROM barbershops WHERE id = :id LIMIT 1")
    BarbershopEntity getByIdSync(long id);

    @Query("SELECT * FROM barbershops WHERE ownerId = :ownerId")
    LiveData<List<BarbershopEntity>> getByOwnerId(long ownerId);

    @Query("SELECT * FROM barbershops")
    LiveData<List<BarbershopEntity>> getAll();

    @Query("SELECT * FROM barbershops WHERE name LIKE '%' || :name || '%'")
    LiveData<List<BarbershopEntity>> searchByName(String name);

    @Query("UPDATE barbershops SET rating = :rating WHERE id = :id")
    void updateRating(long id, float rating);

    @Query("SELECT * FROM barbershops WHERE rating >= :minRating")
    LiveData<List<BarbershopEntity>> filterByRating(float minRating);

    @Query("SELECT b.* FROM barbershops b " +
           "INNER JOIN favorites f ON b.id = f.barbershopId " +
           "WHERE f.userId = :userId " +
           "ORDER BY f.createdAt DESC")
    LiveData<List<BarbershopEntity>> getFavoriteBarbershops(long userId);
}
