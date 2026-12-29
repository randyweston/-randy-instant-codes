package com.jbntech.automatu.room.dao;

import androidx.lifecycle.LiveData;
import com.jbntech.automatu.room.entities.ScheduledUssdEntity;
import java.util.List;

/* JADX INFO: loaded from: classes3.dex */
public interface ScheduledUssdDao {
    void deleteAll();

    void deleteOne(int id);

    List<ScheduledUssdEntity> findAll();

    ScheduledUssdEntity findLastInserted();

    ScheduledUssdEntity findOneById(int id);

    LiveData<List<ScheduledUssdEntity>> getAllScheduledUssd();

    void insert(List<ScheduledUssdEntity> scheduledUssdList);

    void insertOne(ScheduledUssdEntity scheduledUssd);

    void updateOne(ScheduledUssdEntity scheduledUssd);
}
