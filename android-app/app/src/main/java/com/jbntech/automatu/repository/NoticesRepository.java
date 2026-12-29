package com.jbntech.automatu.repository;

import androidx.lifecycle.LiveData;
import androidx.paging.LivePagedListBuilder;
import androidx.paging.PagedList;
import com.jbntech.automatu.MyApplication;
import com.jbntech.automatu.room.AppDb;
import com.jbntech.automatu.room.dao.NoticesDao;
import com.jbntech.automatu.room.entities.NoticesEntity;
import java.util.List;

/* JADX INFO: loaded from: classes3.dex */
public class NoticesRepository {
    private final AppDb appDatabase;
    private final NoticesDao noticesDao;

    public NoticesRepository() {
        AppDb appDb = AppDb.getInstance(MyApplication.getContext());
        this.appDatabase = appDb;
        this.noticesDao = appDb.noticesDao();
    }

    public void insertList(List<NoticesEntity> noticesList) {
        new ObservableDbInsert(this.noticesDao).makeInsertListCall(noticesList);
    }

    public void insertOne(NoticesEntity notice) {
        new ObservableDbInsert(this.noticesDao).makeInsertObjectCall(notice);
    }

    public void insertOneSync(NoticesEntity notice) {
        this.noticesDao.insertOne(notice);
    }

    public LiveData<PagedList<NoticesEntity>> getNoticesPaged(PagedList.Config config) {
        return new LivePagedListBuilder(this.noticesDao.getAllNoticesPaged(), config).build();
    }

    public NoticesEntity findOneById(Long id) {
        return this.noticesDao.findOneById(id);
    }

    public void deleteOne(long id) {
        this.noticesDao.deleteOne(id);
    }

    public void deleteAll() {
        this.noticesDao.deleteAll();
    }
}
