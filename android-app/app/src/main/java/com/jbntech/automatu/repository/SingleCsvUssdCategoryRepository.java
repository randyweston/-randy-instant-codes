package com.jbntech.automatu.repository;

import androidx.lifecycle.LiveData;
import com.jbntech.automatu.MyApplication;
import com.jbntech.automatu.room.AppDb;
import com.jbntech.automatu.room.dao.SingleUssdCsvCategoryDao;
import com.jbntech.automatu.room.entities.SingleUssdCsvCategoryEntity;
import java.util.List;

/* JADX INFO: loaded from: classes3.dex */
public class SingleCsvUssdCategoryRepository {
    private final AppDb appDatabase;
    private final SingleUssdCsvCategoryDao singleUssdCsvCategoryDao;

    public SingleCsvUssdCategoryRepository() {
        AppDb appDb = AppDb.getInstance(MyApplication.getContext());
        this.appDatabase = appDb;
        this.singleUssdCsvCategoryDao = appDb.singleUssdExcelCategoryDao();
    }

    public LiveData<List<SingleUssdCsvCategoryEntity>> findAll() {
        return this.singleUssdCsvCategoryDao.getAllSingleUssdCsvCategory();
    }

    public SingleUssdCsvCategoryEntity findOneById(String id) {
        return this.singleUssdCsvCategoryDao.findOneById(id);
    }

    public void insertList(List<SingleUssdCsvCategoryEntity> singleUssdCsvCategoryEntityList) {
        new ObservableDbInsert(this.singleUssdCsvCategoryDao).makeInsertListCall(singleUssdCsvCategoryEntityList);
    }

    public void insertOne(SingleUssdCsvCategoryEntity singleUssdExcelCategory) {
        this.singleUssdCsvCategoryDao.insertOne(singleUssdExcelCategory);
    }

    public void updateOne(SingleUssdCsvCategoryEntity singleUssdExcelCategory) {
        this.singleUssdCsvCategoryDao.updateOne(singleUssdExcelCategory);
    }

    public SingleUssdCsvCategoryEntity findLastInserted() {
        return this.singleUssdCsvCategoryDao.findLastInserted();
    }

    public void deleteOne(String id) {
        this.singleUssdCsvCategoryDao.deleteOne(id);
    }

    public void deleteAll() {
        this.singleUssdCsvCategoryDao.deleteAll();
    }
}
