package com.jbntech.automatu.room.dao;

import androidx.lifecycle.LiveData;
import com.jbntech.automatu.room.entities.SingleUssdCsvCategoryEntity;
import java.util.List;

/* JADX INFO: loaded from: classes3.dex */
public interface SingleUssdCsvCategoryDao {
    void deleteAll();

    void deleteOne(String id);

    SingleUssdCsvCategoryEntity findLastInserted();

    SingleUssdCsvCategoryEntity findOneById(String id);

    LiveData<List<SingleUssdCsvCategoryEntity>> getAllSingleUssdCsvCategory();

    void insert(List<SingleUssdCsvCategoryEntity> singleUssdCsvCategoryEntityList);

    void insertOne(SingleUssdCsvCategoryEntity singleUssdExcelCategory);

    void updateOne(SingleUssdCsvCategoryEntity singleUssdExcelCategory);
}
