package com.jbntech.automatu.globalm;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.Log;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.app.NotificationCompat;
import com.jbntech.automatu.MainActivity2;
import com.jbntech.automatu.R;
import com.jbntech.automatu.data.sqlite.LocalDb;
import com.jbntech.automatu.repository.ScheduledUssdRepository;
import com.jbntech.automatu.room.entities.ScheduledUssdEntity;
import java.util.List;
import com.jbntech.automatu.service.RunScheduledUSSDService;
import com.jbntech.automatu.util.SessionManager;
import java.util.ArrayList;
import java.util.Arrays;
import org.apache.commons.lang3.StringUtils;

/* JADX INFO: loaded from: classes3.dex */
public class CustomMethods {
    public static final int SIM_INDEX_1 = 0;
    public static final int SIM_INDEX_2 = 1;
    public static long TIME_DAILY = 86400000;
    public static long TIME_MONTHLY = 2592000000L;
    public static long TIME_WEEKLY = 604800000;
    private AlarmManager am;
    private Context context;
    private LocalDb localDb;
    private PendingIntent pendingIntent;
    private SessionManager sm;

    public CustomMethods() {
    }

    public CustomMethods(Context context) {
        this.context = context;
        this.sm = new SessionManager(context);
        this.localDb = new LocalDb(context);
    }

    public String[] bottomSheetText() {
        return new String[]{"Update USSD", "Delete"};
    }

    public Drawable[] bottomSheetDrawable() {
        return new Drawable[]{AppCompatResources.getDrawable(this.context, R.drawable.ic_edit_black_24dp), AppCompatResources.getDrawable(this.context, R.drawable.ic_delete_forever_black_24dp)};
    }

    public ArrayList<String> optionsArray(String options) {
        return new ArrayList<>(Arrays.asList(options.split("[*]")));
    }

    public ArrayList<String> optionsArrayOld(String options) {
        String str = options + "*";
        ArrayList<String> arrayList = new ArrayList<>();
        String str2 = "";
        for (int i = 0; i < str.length(); i++) {
            if (str.charAt(i) != '*') {
                str2 = str2 + str.charAt(i);
            } else {
                arrayList.add(str2);
                str2 = "";
            }
        }
        return arrayList;
    }

    public void getAllScheduledAlarms() {
        List<ScheduledUssdEntity> schedules = new ScheduledUssdRepository().findAll();
        long now = System.currentTimeMillis();
        for (ScheduledUssdEntity schedule : schedules) {
            long next;
            try {
                next = Long.parseLong(schedule.getNextScheduledDate());
            } catch (RuntimeException invalidDate) {
                continue;
            }
            if (schedule.getRepeating() == 0) {
                if (next > now) resetUSSDSchedule(schedule.getId(), next, 0, 0L);
                continue;
            }
            String intervalName = schedule.getRepeatingInterval();
            if (intervalName == null) continue;
            long interval = intervalName.equalsIgnoreCase(this.context.getString(R.string.daily)) ? TIME_DAILY
                    : intervalName.equalsIgnoreCase(this.context.getString(R.string.weekly)) ? TIME_WEEKLY
                    : intervalName.equalsIgnoreCase(this.context.getString(R.string.monthly)) ? TIME_MONTHLY : 0L;
            if (interval == 0L) continue;
            if (next <= now) {
                next += ((now - next) / interval + 1L) * interval;
                schedule.setNextScheduledDate(String.valueOf(next));
                new ScheduledUssdRepository().updateOne(schedule);
            }
            resetUSSDSchedule(schedule.getId(), next, 1, interval);
        }
    }

    public void resetUSSDSchedule(int scheduleId, long scheduled_date, int repeating, long REPEATING_INTERVAL) {
        Intent intent = new Intent(this.context, (Class<?>) RunScheduledUSSDService.class);
        intent.putExtra("scheduleId", scheduleId);
        this.pendingIntent = PendingIntent.getBroadcast(this.context, scheduleId, intent, Build.VERSION.SDK_INT >= 33 ? 33554432 : 1073741824);
        this.am = (AlarmManager) this.context.getSystemService(NotificationCompat.CATEGORY_ALARM);
        if (repeating == 1) {
            Log.d("ResetAlarmRep", "Reset Repeating Alarm date: " + scheduled_date + " id: " + scheduleId + " interval: " + REPEATING_INTERVAL);
            this.am.setInexactRepeating(0, scheduled_date, REPEATING_INTERVAL, this.pendingIntent);
        } else if (repeating == 0) {
            Log.d("ResetAlarmOne", "reset Onetime Alarm date: " + scheduled_date + " id: " + scheduleId);
            this.am.setExact(0, scheduled_date, this.pendingIntent);
        }
    }

    public void cancelSpecificAlarm(int scheduleId) {
        Intent intent = new Intent(this.context, (Class<?>) RunScheduledUSSDService.class);
        intent.putExtra("scheduleId", scheduleId);
        PendingIntent broadcast = PendingIntent.getBroadcast(this.context, scheduleId, intent, Build.VERSION.SDK_INT >= 33 ? 33554432 : 134217728);
        this.pendingIntent = broadcast;
        broadcast.cancel();
    }

    public void goBackBasedOnSource(String source) {
        if (source.equalsIgnoreCase("mainActivity")) {
            return;
        }
        this.context.startActivity(new Intent(this.context, (Class<?>) MainActivity2.class));
    }

    public void addSampleTrans() {
        this.localDb.saveSingleUSSD("Sample USSD", "This is a sample USSD", "*111#", "1*2*3*4");
        this.localDb.saveScheduledUSSD("Sample USSD", "This is a sample USSD", "*111#", "1*2*3*4", "1611180000000", 0, "Monthly", 0);
        this.sm.setSampleAdded(true);
    }
}
