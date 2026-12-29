package com.jbntech.automatu.viewmodel;

import android.app.Application;
import android.content.Context;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.paging.PagedList;
import com.jbntech.automatu.MyApplication;
import com.jbntech.automatu.R;
import com.jbntech.automatu.globalm.CustomMethods;
import com.jbntech.automatu.repository.NoticesRepository;
import com.jbntech.automatu.repository.ScheduledUssdRepository;
import com.jbntech.automatu.repository.SingleCsvUssdCategoryRepository;
import com.jbntech.automatu.repository.SingleCsvUssdCodesRepository;
import com.jbntech.automatu.repository.SingleUssdRepository;
import com.jbntech.automatu.repository.TransactionHistoryRepository;
import com.jbntech.automatu.room.entities.NoticesEntity;
import com.jbntech.automatu.room.entities.ScheduledUssdEntity;
import com.jbntech.automatu.room.entities.SingleUssdCsvCategoryEntity;
import com.jbntech.automatu.room.entities.SingleUssdCsvCodesEntity;
import com.jbntech.automatu.room.entities.SingleUssdEntity;
import com.jbntech.automatu.room.entities.TransactionHistoryEntity;
import com.jbntech.automatu.util.PagedListConfig;
import com.jbntech.automatu.util.SessionManager;
import java.util.Date;
import java.util.List;
import java.util.ListIterator;

/* JADX INFO: loaded from: classes3.dex */
public class UssdDataViewModel extends AndroidViewModel {
    private final Application application;
    private final Context context;
    public LiveData<PagedList<NoticesEntity>> noticesListPaged;
    private final NoticesRepository noticesRepository;
    public LiveData<List<ScheduledUssdEntity>> scheduledUssdListLiveData;
    private final ScheduledUssdRepository scheduledUssdRepository;
    private final SingleCsvUssdCategoryRepository singleCsvUssdCategoryRepository;
    private final SingleCsvUssdCodesRepository singleCsvUssdCodesRepository;
    public LiveData<List<SingleUssdCsvCategoryEntity>> singleUssdExcelCategoryLiveData;
    public LiveData<List<SingleUssdEntity>> singleUssdListLiveData;
    private final SingleUssdRepository singleUssdRepository;
    private final SessionManager sm;
    private final TransactionHistoryRepository transactionHistoryRepository;
    public LiveData<PagedList<TransactionHistoryEntity>> transactionsListPaged;
    public LiveData<PagedList<SingleUssdCsvCodesEntity>> ussdExcelCodesListPaged;

    public UssdDataViewModel(Application application) {
        super(application);
        this.application = application;
        this.context = MyApplication.getContext();
        this.sm = new SessionManager(application);
        this.scheduledUssdRepository = new ScheduledUssdRepository();
        this.singleUssdRepository = new SingleUssdRepository();
        this.transactionHistoryRepository = new TransactionHistoryRepository();
        this.noticesRepository = new NoticesRepository();
        this.singleCsvUssdCategoryRepository = new SingleCsvUssdCategoryRepository();
        this.singleCsvUssdCodesRepository = new SingleCsvUssdCodesRepository();
    }

    public void deleteAllTransactions() {
        this.transactionHistoryRepository.deleteAll();
    }

    public void getTransactionListPaged() {
        this.transactionsListPaged = this.transactionHistoryRepository.getTransactionsPaged(new PagedListConfig().pagedListConfig());
    }

    public void getNoticesListPaged() {
        this.noticesListPaged = this.noticesRepository.getNoticesPaged(new PagedListConfig().pagedListConfig());
    }

    public void deleteAllNotices() {
        this.noticesRepository.deleteAll();
    }

    public void getSingleUssdList() {
        this.singleUssdListLiveData = this.singleUssdRepository.findAll();
    }

    public void getScheduledUssdList() {
        this.scheduledUssdListLiveData = this.scheduledUssdRepository.getAllScheduledUssd();
    }

    public void getSingleUssdExcelCategoryList() {
        this.singleUssdExcelCategoryLiveData = this.singleCsvUssdCategoryRepository.findAll();
    }

    public void getUssdExcelCodesListPaged(String categoryId) {
        this.ussdExcelCodesListPaged = this.singleCsvUssdCodesRepository.getUploadedExcelUssdPaged(new PagedListConfig().pagedListConfig(), categoryId);
    }

    public void insertSingleUssd(List<SingleUssdEntity> singleUssdList) {
        this.singleUssdRepository.insertList(singleUssdList);
    }

    public void updateSingleUssd(SingleUssdEntity singleUssd) {
        this.singleUssdRepository.updateOne(singleUssd);
    }

    public void insertScheduledUssd(List<ScheduledUssdEntity> scheduledUssdList) {
        this.scheduledUssdRepository.insertList(scheduledUssdList);
    }

    public ScheduledUssdEntity insertScheduledUssdAndGet(List<ScheduledUssdEntity> scheduledUssdList) {
        return this.scheduledUssdRepository.insertListAndGetLast(scheduledUssdList);
    }

    public void updateScheduledUssd(ScheduledUssdEntity scheduledUssdEntity) {
        this.scheduledUssdRepository.updateOne(scheduledUssdEntity);
    }

    public void insertSingleUssdExcelCategory(List<SingleUssdCsvCategoryEntity> singleUssdExcelCategoryList) {
        this.singleCsvUssdCategoryRepository.insertList(singleUssdExcelCategoryList);
    }

    public void insertUssdExcelCodes(List<SingleUssdCsvCodesEntity> singleUssdCsvCodesEntityList) {
        this.singleCsvUssdCodesRepository.insertList(singleUssdCsvCodesEntityList);
    }

    public void updateSingleUssdExcelCategory(SingleUssdCsvCategoryEntity singleUssdExcelCategory) {
        this.singleCsvUssdCategoryRepository.updateOne(singleUssdExcelCategory);
    }

    public void updateUssdExcelCodes(SingleUssdCsvCodesEntity singleUssdExcelCodes) {
        this.singleCsvUssdCodesRepository.updateOne(singleUssdExcelCodes);
    }

    public void updateAllUssdExcelCodesStatus(String executionStatus, String categoryId) {
        this.singleCsvUssdCodesRepository.updateAllStatus(executionStatus, categoryId);
    }

    public ScheduledUssdEntity findLastInsertedItem() {
        return this.scheduledUssdRepository.findLastInserted();
    }

    public void getAllScheduledAlarms() {
        long j;
        CustomMethods customMethods = new CustomMethods(MyApplication.getContext());
        ListIterator<ScheduledUssdEntity> listIterator = this.scheduledUssdRepository.findAll().listIterator();
        while (listIterator.hasNext()) {
            ScheduledUssdEntity next = listIterator.next();
            long j2 = Long.parseLong(next.getScheduledDate());
            long jCurrentTimeMillis = System.currentTimeMillis();
            Date date = new Date(j2);
            if (next.getRepeating() == 0 && date.after(new Date(jCurrentTimeMillis))) {
                customMethods.resetUSSDSchedule(next.getId(), Long.parseLong(next.getScheduledDate()), next.getRepeating(), 0L);
            }
            if (next.getRepeating() == 1) {
                if (date.before(new Date(jCurrentTimeMillis))) {
                    long j3 = jCurrentTimeMillis - j2;
                    long j4 = next.getRepeatingInterval().equalsIgnoreCase(this.context.getString(R.string.daily)) ? CustomMethods.TIME_DAILY - j3 : 0L;
                    if (next.getRepeatingInterval().equalsIgnoreCase(this.context.getString(R.string.weekly))) {
                        j4 = CustomMethods.TIME_WEEKLY - j3;
                    }
                    if (next.getRepeatingInterval().equalsIgnoreCase(this.context.getString(R.string.monthly))) {
                        j4 = CustomMethods.TIME_MONTHLY - j3;
                    }
                    j2 = jCurrentTimeMillis + j4;
                }
                if (next.getRepeatingInterval().equalsIgnoreCase(this.context.getString(R.string.daily))) {
                    j = j2;
                    customMethods.resetUSSDSchedule(next.getId(), j, next.getRepeating(), CustomMethods.TIME_DAILY);
                } else {
                    j = j2;
                }
                if (next.getRepeatingInterval().equalsIgnoreCase(this.context.getString(R.string.weekly))) {
                    customMethods.resetUSSDSchedule(next.getId(), j, next.getRepeating(), CustomMethods.TIME_WEEKLY);
                }
                if (next.getRepeatingInterval().equalsIgnoreCase(this.context.getString(R.string.monthly))) {
                    customMethods.resetUSSDSchedule(next.getId(), j, next.getRepeating(), CustomMethods.TIME_MONTHLY);
                }
            }
        }
    }
}
