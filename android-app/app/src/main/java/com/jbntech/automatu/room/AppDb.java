package com.jbntech.automatu.room;

import android.content.Context;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.jbntech.automatu.room.dao.NoticesDao;
import com.jbntech.automatu.room.dao.ScheduledUssdDao;
import com.jbntech.automatu.room.dao.SingleUssdCsvCategoryDao;
import com.jbntech.automatu.room.dao.SingleUssdCsvCodesDao;
import com.jbntech.automatu.room.dao.SingleUssdDao;
import com.jbntech.automatu.room.dao.TransactionHistoryDao;

/* JADX INFO: loaded from: classes3.dex */
public abstract class AppDb extends RoomDatabase {
    public static final String DATABASE_NAME = "automatudb";
    public static AppDb INSTANCE;
    public static final RoomDatabase.Callback callBack = new RoomDatabase.Callback() {
        @Override
        public void onCreate(SupportSQLiteDatabase database) {
            super.onCreate(database);
            database.execSQL("INSERT INTO singleUssd (ussdName, ussdDescription, ussdShortCode, ussdOptions) VALUES (?, ?, ?, ?)", new Object[]{"Check Airtime", "Check airtime balance", "*124#", "1"});
            database.execSQL("INSERT INTO singleUssd (ussdName, ussdDescription, ussdShortCode, ussdOptions) VALUES (?, ?, ?, ?)", new Object[]{"Check subscriptions", "Manage subscriptions", "*175#", "1"});
            database.execSQL("INSERT INTO singleUssd (ussdName, ussdDescription, ussdShortCode, ussdOptions) VALUES (?, ?, ?, ?)", new Object[]{"Check number", "Find your mobile number", "*156#", "1"});
            database.execSQL("INSERT INTO singleUssd (ussdName, ussdDescription, ussdShortCode, ussdOptions) VALUES (?, ?, ?, ?)", new Object[]{"Mashup data", "Open the Mashup data menu", "*567#", "1*1*0.07*4*1"});
        }

        @Override
        public void onOpen(SupportSQLiteDatabase database) {
            super.onOpen(database);
            database.execSQL(
                    "UPDATE singleUssd SET ussdOptions = ? WHERE ussdName = ? AND ussdShortCode = ? AND ussdOptions = ?",
                    new Object[]{"1*1*0.07*4*1", "Mashup data", "*567#", "1*1*1*2*0.07*4*1"});
        }
    };

    public abstract NoticesDao noticesDao();

    public abstract ScheduledUssdDao scheduledUssdDao();

    public abstract SingleUssdDao singleUssdDao();

    public abstract SingleUssdCsvCategoryDao singleUssdExcelCategoryDao();

    public abstract SingleUssdCsvCodesDao singleUssdExcelCodesDao();

    public abstract TransactionHistoryDao transactionHistoryDao();

    public static AppDb getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDb.class) {
                if (INSTANCE == null) {
                    INSTANCE = (AppDb) Room.databaseBuilder(context.getApplicationContext(), AppDb.class, DATABASE_NAME).fallbackToDestructiveMigration().allowMainThreadQueries().addCallback(callBack).build();
                }
            }
        }
        return INSTANCE;
    }

}
