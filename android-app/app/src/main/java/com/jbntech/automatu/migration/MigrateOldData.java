package com.jbntech.automatu.migration;

import android.content.Context;
import android.database.Cursor;
import androidx.appcompat.app.AlertDialog;
import com.jbntech.automatu.R;
import com.jbntech.automatu.data.sqlite.LocalDb;
import com.jbntech.automatu.repository.NoticesRepository;
import com.jbntech.automatu.repository.ScheduledUssdRepository;
import com.jbntech.automatu.repository.SingleUssdRepository;
import com.jbntech.automatu.repository.TransactionHistoryRepository;
import com.jbntech.automatu.room.entities.NoticesEntity;
import com.jbntech.automatu.room.entities.ScheduledUssdEntity;
import com.jbntech.automatu.room.entities.SingleUssdEntity;
import com.jbntech.automatu.room.entities.TransactionHistoryEntity;
import com.jbntech.automatu.util.SessionManager;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes3.dex */
public class MigrateOldData {
    private AlertDialog alertDialog;
    private final Context context;
    private final LocalDb localDb;
    private final SessionManager sm;
    private final SingleUssdRepository singleUssdRepository = new SingleUssdRepository();
    private final ScheduledUssdRepository scheduledUssdRepository = new ScheduledUssdRepository();
    private final NoticesRepository noticesRepository = new NoticesRepository();
    private final TransactionHistoryRepository transactionHistoryRepository = new TransactionHistoryRepository();

    public MigrateOldData(Context context) {
        this.context = context;
        this.localDb = new LocalDb(context);
        this.sm = new SessionManager(context);
    }

    private void migrateSingleUssdData() {
        Cursor cursorRawQuery = this.localDb.getReadableDatabase().rawQuery("SELECT * FROM table_single_ussd ", null);
        if (cursorRawQuery.getCount() > 0) {
            ArrayList arrayList = new ArrayList();
            while (cursorRawQuery.moveToNext()) {
                String string = cursorRawQuery.getString(0);
                arrayList.add(new SingleUssdEntity(Integer.parseInt(string), cursorRawQuery.getString(1), cursorRawQuery.getString(2), cursorRawQuery.getString(3), cursorRawQuery.getString(4)));
            }
            this.singleUssdRepository.insertList(arrayList);
        }
        cursorRawQuery.close();
    }

    private void migrateScheduleUssdData() {
        Cursor cursorRawQuery = this.localDb.getReadableDatabase().rawQuery("SELECT * FROM table_scheduled_ussd ", null);
        if (cursorRawQuery.getCount() > 0) {
            ArrayList arrayList = new ArrayList();
            while (cursorRawQuery.moveToNext()) {
                int columnIndex = cursorRawQuery.getColumnIndex("id");
                int columnIndex2 = cursorRawQuery.getColumnIndex("name");
                int columnIndex3 = cursorRawQuery.getColumnIndex("descr");
                int columnIndex4 = cursorRawQuery.getColumnIndex("ussdcode");
                int columnIndex5 = cursorRawQuery.getColumnIndex("ussdoptions");
                int columnIndex6 = cursorRawQuery.getColumnIndex(LocalDb.SCHEDULED_COL_SCHED_DATE);
                int columnIndex7 = cursorRawQuery.getColumnIndex(LocalDb.SCHEDULED_COL_NEXT_SCHED_DATE);
                int columnIndex8 = cursorRawQuery.getColumnIndex(LocalDb.SCHEDULED_COL_REPEATING);
                int columnIndex9 = cursorRawQuery.getColumnIndex(LocalDb.SCHEDULED_COL_REPEAT_INTERVAL);
                int columnIndex10 = cursorRawQuery.getColumnIndex(LocalDb.SCHEDULED_COL_DEFAULT_SIM);
                String string = cursorRawQuery.getString(columnIndex);
                String string2 = cursorRawQuery.getString(columnIndex2);
                String string3 = cursorRawQuery.getString(columnIndex3);
                String string4 = cursorRawQuery.getString(columnIndex4);
                String string5 = cursorRawQuery.getString(columnIndex5);
                String string6 = cursorRawQuery.getString(columnIndex6);
                String string7 = cursorRawQuery.getString(columnIndex7);
                String string8 = cursorRawQuery.getString(columnIndex8);
                arrayList.add(new ScheduledUssdEntity(Integer.parseInt(string), string2, string3, string4, string5, string6, string7, Integer.parseInt(string8), cursorRawQuery.getString(columnIndex9), Integer.parseInt(cursorRawQuery.getString(columnIndex10))));
            }
            this.scheduledUssdRepository.insertList(arrayList);
        }
        cursorRawQuery.close();
    }

    private void migrateNoticesData() {
        Cursor cursorRawQuery = this.localDb.getReadableDatabase().rawQuery("SELECT * FROM table_notices ", null);
        if (cursorRawQuery.getCount() > 0) {
            ArrayList arrayList = new ArrayList();
            while (cursorRawQuery.moveToNext()) {
                String string = cursorRawQuery.getString(0);
                arrayList.add(new NoticesEntity(Long.valueOf(Long.parseLong(string)), cursorRawQuery.getString(1), cursorRawQuery.getString(2)));
            }
            this.noticesRepository.insertList(arrayList);
        }
        cursorRawQuery.close();
    }

    private void migrateTransactionHistoryData() {
        Cursor cursorRawQuery = this.localDb.getReadableDatabase().rawQuery("SELECT * FROM table_trans_history ", null);
        if (cursorRawQuery.getCount() > 0) {
            ArrayList arrayList = new ArrayList();
            while (cursorRawQuery.moveToNext()) {
                String string = cursorRawQuery.getString(0);
                arrayList.add(new TransactionHistoryEntity(Long.valueOf(Long.parseLong(string)), cursorRawQuery.getString(1), cursorRawQuery.getString(2)));
            }
            this.transactionHistoryRepository.insertList(arrayList);
        }
        cursorRawQuery.close();
    }

    public void migrateAllData() {
        if (this.sm.isDataMigrated()) {
            return;
        }
        showMigrationDialog();
        migrateSingleUssdData();
        migrateScheduleUssdData();
        migrateNoticesData();
        migrateTransactionHistoryData();
        this.alertDialog.dismiss();
        this.sm.setDataMigrated(true);
    }

    private void showMigrationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this.context);
        builder.setTitle(this.context.getString(R.string.loading));
        builder.setMessage(this.context.getString(R.string.migrating_data_text));
        builder.setCancelable(false);
        AlertDialog alertDialogCreate = builder.create();
        this.alertDialog = alertDialogCreate;
        alertDialogCreate.show();
    }
}
