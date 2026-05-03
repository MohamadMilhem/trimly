package com.trimly.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.trimly.data.local.entity.ServiceEntity;

import java.util.List;

@Dao
public interface ServiceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(ServiceEntity service);

    @Update
    void update(ServiceEntity service);

    @Delete
    void delete(ServiceEntity service);

    @Query("SELECT * FROM services WHERE id = :id")
    LiveData<ServiceEntity> getById(long id);

    @Query("SELECT * FROM services WHERE id = :id LIMIT 1")
    ServiceEntity getByIdSync(long id);

    @Query("SELECT * FROM services WHERE barbershopId = :barbershopId")
    LiveData<List<ServiceEntity>> getByBarbershopId(long barbershopId);

    @Query("SELECT * FROM services")
    LiveData<List<ServiceEntity>> getAll();

    @Query("SELECT * FROM services WHERE price BETWEEN :minPrice AND :maxPrice")
    LiveData<List<ServiceEntity>> filterByPrice(double minPrice, double maxPrice);
}
