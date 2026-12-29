package com.jbntech.automatu.repository;

import androidx.lifecycle.LiveData;
import androidx.paging.LivePagedListBuilder;
import androidx.paging.PagedList;
import com.jbntech.automatu.MyApplication;
import com.jbntech.automatu.room.AppDb;
import com.jbntech.automatu.room.dao.SingleUssdCsvCodesDao;
import com.jbntech.automatu.room.entities.SingleUssdCsvCodesEntity;
import java.util.List;

/* JADX INFO: loaded from: classes3.dex */
public class SingleCsvUssdCodesRepository {
    private final AppDb appDatabase;
    private final SingleUssdCsvCodesDao singleUssdCsvCodesDao;

    public SingleCsvUssdCodesRepository() {
        AppDb appDb = AppDb.getInstance(MyApplication.getContext());
        this.appDatabase = appDb;
        this.singleUssdCsvCodesDao = appDb.singleUssdExcelCodesDao();
    }

    public LiveData<PagedList<SingleUssdCsvCodesEntity>> getUploadedExcelUssdPaged(PagedList.Config config, String categoryId) {
        return new LivePagedListBuilder(this.singleUssdCsvCodesDao.getAllSingleUssdCsvCodes(categoryId), config).build();
    }

    public void insertList(List<SingleUssdCsvCodesEntity> singleUssdCsvCodesEntityList) {
        new ObservableDbInsert(this.singleUssdCsvCodesDao).makeInsertListCall(singleUssdCsvCodesEntityList);
    }

    public SingleUssdCsvCodesEntity findOneById(String id) {
        return this.singleUssdCsvCodesDao.findOneById(id);
    }

    public SingleUssdCsvCodesEntity findOneByCategoryIdAndExecutionStatus(String categoryId, String executionStatus) {
        return this.singleUssdCsvCodesDao.findOneByCategoryIdAndExecutionStatus(categoryId, executionStatus);
    }

    public void updateOne(SingleUssdCsvCodesEntity singleUssdExcelCodes) {
        this.singleUssdCsvCodesDao.updateOne(singleUssdExcelCodes);
    }

    public void updateOneStatusById(String id, String executionStatus) {
        this.singleUssdCsvCodesDao.updateOneStatusById(executionStatus, id);
    }

    public void updateOneUpdatedAtTimestampById(String id, Long updatedAt) {
        this.singleUssdCsvCodesDao.updateOneUpdatedAtTimestampById(id, updatedAt);
    }

    public void updateAllStatus(String executionStatus, String categoryId) {
        this.singleUssdCsvCodesDao.updateAllStatus(executionStatus, categoryId);
    }

    public void deleteOne(String id) {
        this.singleUssdCsvCodesDao.deleteOne(id);
    }

    public void deleteAll(String categoryId) {
        this.singleUssdCsvCodesDao.deleteAllByCategoryId(categoryId);
    }
}
