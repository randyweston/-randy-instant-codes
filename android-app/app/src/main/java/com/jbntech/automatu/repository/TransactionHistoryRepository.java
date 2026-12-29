package com.jbntech.automatu.repository;

import androidx.lifecycle.LiveData;
import androidx.paging.LivePagedListBuilder;
import androidx.paging.PagedList;
import com.jbntech.automatu.MyApplication;
import com.jbntech.automatu.data.sqlite.LocalDb;
import com.jbntech.automatu.room.AppDb;
import com.jbntech.automatu.room.dao.TransactionHistoryDao;
import com.jbntech.automatu.room.entities.TransactionHistoryEntity;
import java.util.List;

/* JADX INFO: loaded from: classes3.dex */
public class TransactionHistoryRepository {
    private final AppDb appDatabase;
    private final TransactionHistoryDao transactionHistoryDao;

    public TransactionHistoryRepository() {
        AppDb appDb = AppDb.getInstance(MyApplication.getContext());
        this.appDatabase = appDb;
        this.transactionHistoryDao = appDb.transactionHistoryDao();
    }

    public LiveData<PagedList<TransactionHistoryEntity>> getTransactionsPaged(PagedList.Config config) {
        return new LivePagedListBuilder(this.transactionHistoryDao.getAllTransactionsPaged(), config).build();
    }

    public void insertList(List<TransactionHistoryEntity> transactionHistoryEntityList) {
        new ObservableDbInsert(this.transactionHistoryDao).makeInsertListCall(transactionHistoryEntityList);
    }

    public void insertListSync(List<TransactionHistoryEntity> transactionHistoryEntityList) {
        this.transactionHistoryDao.insert(transactionHistoryEntityList);
    }

    public int countTransactions() {
        return this.transactionHistoryDao.countTransactions();
    }

    public TransactionHistoryEntity findOneById(Long id) {
        return this.transactionHistoryDao.findOneById(id);
    }

    public void deleteOne(Long id) {
        this.transactionHistoryDao.deleteOne(id.longValue());
    }

    public void deleteAll() {
        this.transactionHistoryDao.deleteAll();
        new LocalDb(MyApplication.getContext()).deleteAllTransactionHistory();
    }
}
