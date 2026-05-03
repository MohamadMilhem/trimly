package com.trimly.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;

import com.trimly.data.local.AppDatabase;
import com.trimly.data.local.dao.ScheduleOverrideDao;
import com.trimly.data.local.entity.ScheduleOverrideEntity;
import com.trimly.util.AppExecutors;

import java.util.List;

public class ScheduleOverrideRepository {

    private final ScheduleOverrideDao scheduleOverrideDao;
    private final AppExecutors executors;

    public ScheduleOverrideRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        this.scheduleOverrideDao = db.scheduleOverrideDao();
        this.executors = AppExecutors.getInstance();
    }

    public LiveData<List<ScheduleOverrideEntity>> getByBarbershopId(long barbershopId) {
        return scheduleOverrideDao.getByBarbershopId(barbershopId);
    }

    public ScheduleOverrideEntity getByBarbershopAndDate(long barbershopId, String date) {
        return scheduleOverrideDao.getByBarbershopAndDate(barbershopId, date);
    }

    public List<ScheduleOverrideEntity> getByBarbershopAndDateRange(long barbershopId, String startDate, String endDate) {
        return scheduleOverrideDao.getByBarbershopAndDateRange(barbershopId, startDate, endDate);
    }

    public void insert(ScheduleOverrideEntity override) {
        executors.diskIO().execute(() -> {
            scheduleOverrideDao.insert(override);
        });
    }

    public void update(ScheduleOverrideEntity override) {
        executors.diskIO().execute(() -> {
            scheduleOverrideDao.update(override);
        });
    }

    public void delete(ScheduleOverrideEntity override) {
        executors.diskIO().execute(() -> {
            scheduleOverrideDao.delete(override);
        });
    }

    public void deleteById(long id) {
        executors.diskIO().execute(() -> {
            scheduleOverrideDao.deleteById(id);
        });
    }
}
