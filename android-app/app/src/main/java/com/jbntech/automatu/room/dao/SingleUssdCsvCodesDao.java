package com.jbntech.automatu.room.dao;

import androidx.paging.DataSource;
import com.jbntech.automatu.room.entities.SingleUssdCsvCodesEntity;
import java.util.List;

/* JADX INFO: loaded from: classes3.dex */
public interface SingleUssdCsvCodesDao {
    void deleteAll();

    void deleteAllByCategoryId(String categoryId);

    void deleteOne(String id);

    SingleUssdCsvCodesEntity findOneByCategoryIdAndExecutionStatus(String categoryId, String executionStatus);

    SingleUssdCsvCodesEntity findOneByExecutionStatus(String executionStatus);

    SingleUssdCsvCodesEntity findOneById(String id);

    DataSource.Factory<Integer, SingleUssdCsvCodesEntity> getAllSingleUssdCsvCodes(String categoryId);

    void insert(List<SingleUssdCsvCodesEntity> singleUssdCsvCodesEntityList);

    void insertOne(SingleUssdCsvCodesEntity singleUssdExcelCodes);

    void updateAllStatus(String executionStatus, String categoryId);

    void updateOne(SingleUssdCsvCodesEntity singleUssdExcelCodes);

    void updateOneStatusById(String executionStatus, String id);

    void updateOneUpdatedAtTimestampById(String id, Long updatedAt);
}
