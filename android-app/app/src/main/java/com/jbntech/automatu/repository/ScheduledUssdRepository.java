package com.jbntech.automatu.repository;

import androidx.lifecycle.LiveData;
import com.jbntech.automatu.MyApplication;
import com.jbntech.automatu.room.AppDb;
import com.jbntech.automatu.room.dao.ScheduledUssdDao;
import com.jbntech.automatu.room.entities.ScheduledUssdEntity;
import java.util.List;

/* JADX INFO: loaded from: classes3.dex */
public class ScheduledUssdRepository {
    private final AppDb appDatabase;
    private final ScheduledUssdDao scheduledUssdDao;

    public ScheduledUssdRepository() {
        AppDb appDb = AppDb.getInstance(MyApplication.getContext());
        this.appDatabase = appDb;
        this.scheduledUssdDao = appDb.scheduledUssdDao();
    }

    public LiveData<List<ScheduledUssdEntity>> getAllScheduledUssd() {
        return this.scheduledUssdDao.getAllScheduledUssd();
    }

    public List<ScheduledUssdEntity> findAll() {
        return this.scheduledUssdDao.findAll();
    }

    public ScheduledUssdEntity findOneById(int id) {
        return this.scheduledUssdDao.findOneById(id);
    }

    public ScheduledUssdEntity findLastInserted() {
        return this.scheduledUssdDao.findLastInserted();
    }

    public void insertList(List<ScheduledUssdEntity> scheduledUssdEntityList) {
        new ObservableDbInsert(this.scheduledUssdDao).makeInsertListCall(scheduledUssdEntityList);
    }

    public ScheduledUssdEntity insertListAndGetLast(List<ScheduledUssdEntity> schedules) {
        this.scheduledUssdDao.insert(schedules);
        return this.scheduledUssdDao.findLastInserted();
    }

    public void updateOne(ScheduledUssdEntity scheduledUssdEntity) {
        this.scheduledUssdDao.updateOne(scheduledUssdEntity);
    }

    public void deleteOne(int id) {
        this.scheduledUssdDao.deleteOne(id);
    }

    public void deleteAll() {
        this.scheduledUssdDao.deleteAll();
    }
}
