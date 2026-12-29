package com.jbntech.automatu.repository;

import androidx.lifecycle.LiveData;
import com.jbntech.automatu.MyApplication;
import com.jbntech.automatu.room.AppDb;
import com.jbntech.automatu.room.dao.SingleUssdDao;
import com.jbntech.automatu.room.entities.SingleUssdEntity;
import java.util.List;

/* JADX INFO: loaded from: classes3.dex */
public class SingleUssdRepository {
    private final AppDb appDatabase;
    private final SingleUssdDao singleUssdDao;

    public SingleUssdRepository() {
        AppDb appDb = AppDb.getInstance(MyApplication.getContext());
        this.appDatabase = appDb;
        this.singleUssdDao = appDb.singleUssdDao();
    }

    public LiveData<List<SingleUssdEntity>> findAll() {
        return this.singleUssdDao.getAllSingleUssd();
    }

    public SingleUssdEntity findOneById(int id) {
        return this.singleUssdDao.findOneById(id);
    }

    public SingleUssdEntity findLastInserted() {
        return this.singleUssdDao.findLastInserted();
    }

    public void insertList(List<SingleUssdEntity> singleUssdEntityList) {
        new ObservableDbInsert(this.singleUssdDao).makeInsertListCall(singleUssdEntityList);
    }

    public void updateOne(SingleUssdEntity singleUssd) {
        this.singleUssdDao.updateOne(singleUssd);
    }

    public int countDynamicPlaceholderInserts() {
        return this.singleUssdDao.coundDynamicPlaceholderUssdInserts();
    }

    public void deleteOne(int id) {
        this.singleUssdDao.deleteOne(id);
    }

    public void deleteAll() {
        this.singleUssdDao.deleteAll();
    }
}
