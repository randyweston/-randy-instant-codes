package com.jbntech.automatu.room.dao;

import androidx.paging.DataSource;
import com.jbntech.automatu.room.entities.TransactionHistoryEntity;
import java.util.List;

/* JADX INFO: loaded from: classes3.dex */
public interface TransactionHistoryDao {
    void deleteAll();

    void deleteOne(long id);

    int countTransactions();

    TransactionHistoryEntity findOneById(Long id);

    DataSource.Factory<Integer, TransactionHistoryEntity> getAllTransactionsPaged();

    void insert(List<TransactionHistoryEntity> transactionHistoryList);

    void insertOne(TransactionHistoryEntity transactionHistory);
}
