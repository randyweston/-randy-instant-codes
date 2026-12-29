package com.jbntech.automatu.room.dao;

import androidx.paging.DataSource;
import com.jbntech.automatu.room.entities.NoticesEntity;
import java.util.List;

/* JADX INFO: loaded from: classes3.dex */
public interface NoticesDao {
    void deleteAll();

    void deleteOne(long id);

    NoticesEntity findOneById(Long id);

    DataSource.Factory<Integer, NoticesEntity> getAllNoticesPaged();

    void insert(List<NoticesEntity> noticesList);

    void insertOne(NoticesEntity notice);
}
