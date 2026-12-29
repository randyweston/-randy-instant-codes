package com.jbntech.automatu.room.dao;

import androidx.lifecycle.LiveData;
import com.jbntech.automatu.room.entities.SingleUssdEntity;
import java.util.List;

/* JADX INFO: loaded from: classes3.dex */
public interface SingleUssdDao {
    int coundDynamicPlaceholderUssdInserts();

    void deleteAll();

    void deleteOne(int id);

    SingleUssdEntity findLastInserted();

    SingleUssdEntity findOneById(int id);

    LiveData<List<SingleUssdEntity>> getAllSingleUssd();

    void insert(List<SingleUssdEntity> singleUssdList);

    void insertOne(SingleUssdEntity singleUssd);

    void updateOne(SingleUssdEntity singleUssd);
}
