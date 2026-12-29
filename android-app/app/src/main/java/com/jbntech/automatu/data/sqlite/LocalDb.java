package com.jbntech.automatu.data.sqlite;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import com.jbntech.automatu.R;
import com.jbntech.automatu.globalm.CustomMethods;
import java.util.Date;

/* JADX INFO: loaded from: classes3.dex */
public class LocalDb extends SQLiteOpenHelper {
    private static final String CREATE_TABLE_NOTICES = "CREATE TABLE IF NOT EXISTS table_notices ( id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT, message TEXT , created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP )";
    private static final String CREATE_TABLE_SCHEDULED_USSD = "CREATE TABLE IF NOT EXISTS table_scheduled_ussd ( id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT, name VARCHAR(25) NOT NULL, descr TEXT , ussdcode VARCHAR(20) NOT NULL, ussdoptions TEXT , scheduled_date DATETIME NOT NULL, next_scheduled_date DATETIME NOT NULL, repeating INTEGER(1) NOT NULL,repeating_interval VARCHAR(60) , defaultsim INT(1) NOT NULL DEFAULT '1' )";
    private static final String CREATE_TABLE_SINGLE_USSD = "CREATE TABLE IF NOT EXISTS table_single_ussd ( id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT, name VARCHAR(25) NOT NULL, descr TEXT , ussdcode VARCHAR(20) NOT NULL, ussdoptions TEXT )";
    private static final String CREATE_TABLE_TRANS_HISTORY = "CREATE TABLE IF NOT EXISTS table_trans_history ( id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT, message TEXT , created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP )";
    private static final String DB_NAME = "automatodb";
    private static final int DB_VERSION = 1;
    public static final String NOTICES_COL_CREATED_AT = "created_at";
    public static final String NOTICES_COL_ID = "id";
    public static final String NOTICES_COL_MESSAGE = "message";
    public static final String SCHEDULED_COL_CODE = "ussdcode";
    public static final String SCHEDULED_COL_DEFAULT_SIM = "defaultsim";
    public static final String SCHEDULED_COL_DESC = "descr";
    public static final String SCHEDULED_COL_ID = "id";
    public static final String SCHEDULED_COL_NAME = "name";
    public static final String SCHEDULED_COL_NEXT_SCHED_DATE = "next_scheduled_date";
    public static final String SCHEDULED_COL_OPTIONS = "ussdoptions";
    public static final String SCHEDULED_COL_REPEATING = "repeating";
    public static final String SCHEDULED_COL_REPEAT_INTERVAL = "repeating_interval";
    public static final String SCHEDULED_COL_SCHED_DATE = "scheduled_date";
    public static final String SINGLE_COL_CODE = "ussdcode";
    public static final String SINGLE_COL_DESC = "descr";
    public static final String SINGLE_COL_ID = "id";
    public static final String SINGLE_COL_NAME = "name";
    public static final String SINGLE_COL_OPTIONS = "ussdoptions";
    private static final String TAG = "LocalDb";
    public static final String TB_NOTICES = "table_notices";
    public static final String TB_SCHEDULED_USSD = "table_scheduled_ussd";
    public static final String TB_SINGLE_USSD = "table_single_ussd";
    public static final String TB_TRANS_HOSTORY = "table_trans_history";
    public static final String TRANS_HIS_COL_CREATED_AT = "created_at";
    public static final String TRANS_HIS_COL_ID = "id";
    public static final String TRANS_HIS_COL_MESSAGE = "message";
    private final Context context;

    public LocalDb(Context context) {
        super(context, DB_NAME, (SQLiteDatabase.CursorFactory) null, 1);
        this.context = context;
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_SINGLE_USSD);
        db.execSQL(CREATE_TABLE_SCHEDULED_USSD);
        db.execSQL(CREATE_TABLE_TRANS_HISTORY);
        db.execSQL(CREATE_TABLE_NOTICES);
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS table_single_ussd");
        db.execSQL("DROP TABLE IF EXISTS table_scheduled_ussd");
        db.execSQL("DROP TABLE IF EXISTS table_trans_history");
        db.execSQL("DROP TABLE IF EXISTS table_notices");
        onCreate(db);
    }

    public long saveSingleUSSD(String name, String desc, String code, String options) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", name);
        contentValues.put("descr", desc);
        contentValues.put("ussdcode", code);
        contentValues.put("ussdoptions", options);
        long jInsert = writableDatabase.insert(TB_SINGLE_USSD, "", contentValues);
        Log.d("insert: ", jInsert + " inserted");
        return jInsert;
    }

    public void updateSingleUSSD(String id, String name, String desc, String code, String options) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("id", id);
        contentValues.put("name", name);
        contentValues.put("descr", desc);
        contentValues.put("ussdcode", code);
        contentValues.put("ussdoptions", options);
        Log.d("update: ", writableDatabase.update(TB_SINGLE_USSD, contentValues, "id=" + id, null) + " updated");
    }

    public void deleteSingleUSSD(String id) {
        getWritableDatabase().delete(TB_SINGLE_USSD, "id=" + id, null);
        Log.d("Deleted: ", "deleted");
    }

    public void saveTransaction(String message) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("message", message);
        Log.d("trans_added", writableDatabase.insert(TB_TRANS_HOSTORY, null, contentValues) + " added");
    }

    public void deleteAllTransactionHistory() {
        getWritableDatabase().delete(TB_TRANS_HOSTORY, null, null);
    }

    public void deleteTransaction(String transId) {
        getWritableDatabase().delete(TB_TRANS_HOSTORY, "id=" + transId, null);
    }

    public void saveNotice(String message) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("message", message);
        Log.d("notice_added", writableDatabase.insert(TB_NOTICES, null, contentValues) + " added");
    }

    public void deleteNotice(String noticeId) {
        getWritableDatabase().delete(TB_NOTICES, "id=" + noticeId, null);
    }

    public int getLastSavedScheduledId() {
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT id FROM table_scheduled_ussd", null);
        cursorRawQuery.moveToLast();
        int i = cursorRawQuery.getInt(0);
        cursorRawQuery.close();
        return i;
    }

    public void saveScheduledUSSD(String name, String desc, String code, String options, String scheduledDate, int repeating, String repeatingInterval, int defaultSim) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", name);
        contentValues.put("descr", desc);
        contentValues.put("ussdcode", code);
        contentValues.put("ussdoptions", options);
        contentValues.put(SCHEDULED_COL_SCHED_DATE, scheduledDate);
        contentValues.put(SCHEDULED_COL_NEXT_SCHED_DATE, scheduledDate);
        contentValues.put(SCHEDULED_COL_REPEATING, Integer.valueOf(repeating));
        contentValues.put(SCHEDULED_COL_REPEAT_INTERVAL, repeatingInterval);
        contentValues.put(SCHEDULED_COL_DEFAULT_SIM, Integer.valueOf(defaultSim));
        Log.d("insert: ", writableDatabase.insert(TB_SCHEDULED_USSD, "", contentValues) + " inserted");
    }

    public void updateScheduledUSSD(String id, String name, String desc, String code, String options, String scheduledDate, int repeating, String repeatingInterval, int defaultSim) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("id", id);
        contentValues.put("name", name);
        contentValues.put("descr", desc);
        contentValues.put("ussdcode", code);
        contentValues.put("ussdoptions", options);
        contentValues.put(SCHEDULED_COL_SCHED_DATE, scheduledDate);
        contentValues.put(SCHEDULED_COL_NEXT_SCHED_DATE, scheduledDate);
        contentValues.put(SCHEDULED_COL_REPEATING, Integer.valueOf(repeating));
        contentValues.put(SCHEDULED_COL_REPEAT_INTERVAL, repeatingInterval);
        contentValues.put(SCHEDULED_COL_DEFAULT_SIM, Integer.valueOf(defaultSim));
        Log.d("update: ", writableDatabase.update(TB_SCHEDULED_USSD, contentValues, "id=" + id, null) + " update");
    }

    public void updateScheduleUSSDNextDate(String id, String scheduledDate, String repeatingInterval) {
        Date date = new Date(Long.valueOf(scheduledDate).longValue());
        long time = repeatingInterval.equalsIgnoreCase(this.context.getString(R.string.daily)) ? date.getTime() + CustomMethods.TIME_DAILY : 0L;
        if (repeatingInterval.equalsIgnoreCase(this.context.getString(R.string.weekly))) {
            time = date.getTime() + CustomMethods.TIME_WEEKLY;
        }
        if (repeatingInterval.equalsIgnoreCase(this.context.getString(R.string.monthly))) {
            time = date.getTime() + CustomMethods.TIME_MONTHLY;
        }
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("id", id);
        contentValues.put(SCHEDULED_COL_NEXT_SCHED_DATE, String.valueOf(time));
        Log.d("update: ", writableDatabase.update(TB_SCHEDULED_USSD, contentValues, "id=" + id, null) + " next schedule time updated");
    }

    public void deleteScheduledUSSD(String id) {
        getWritableDatabase().delete(TB_SCHEDULED_USSD, "id=" + id, null);
    }

    public void deleteAll() {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        writableDatabase.execSQL("DELETE FROM table_notices");
        writableDatabase.execSQL("DELETE FROM table_scheduled_ussd");
        writableDatabase.execSQL("DELETE  FROM table_single_ussd");
        writableDatabase.execSQL("DELETE FROM table_trans_history");
        writableDatabase.close();
    }
}
