package com.trimly.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.trimly.data.local.entity.ProfileEntity;

import java.util.List;

@Dao
public interface ProfileDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ProfileEntity profile);

    @Update
    void update(ProfileEntity profile);

    @Delete
    void delete(ProfileEntity profile);

    @Query("SELECT * FROM profiles WHERE id = :id")
    LiveData<ProfileEntity> getById(long id);

    @Query("SELECT * FROM profiles WHERE userId = :userId")
    LiveData<ProfileEntity> getByUserId(long userId);

    @Query("SELECT * FROM profiles")
    LiveData<List<ProfileEntity>> getAll();
}
