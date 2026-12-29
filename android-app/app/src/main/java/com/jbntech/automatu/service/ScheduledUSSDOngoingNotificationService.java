package com.jbntech.automatu.service;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import com.jbntech.automatu.MainActivity2;
import java.util.Calendar;

/* JADX INFO: loaded from: classes3.dex */
public class ScheduledUSSDOngoingNotificationService extends BroadcastReceiver {
    private static long REPEATING_INTERVAL;
    private AlarmManager am;
    private Calendar calendar;
    private Context context;
    private OngoingNotificationBuilderMethod ongoingNotificationBuilderMethod;
    private PendingIntent pendingIntent;
    private final String CHANNEL_SCHEDULED_USSD_ONGOING = "SCHEDULED_USSD_ONGOING_CHANNEL";
    private NotificationCompat.Builder ongoingNotificationBuilder = null;
    private int ussd_repeating = 0;

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        this.context = context;
        Intent intent2 = new Intent(context, (Class<?>) MainActivity2.class);
        this.ongoingNotificationBuilder = new NotificationCompat.Builder(context, "SCHEDULED_USSD_ONGOING_CHANNEL");
        this.ongoingNotificationBuilderMethod = new OngoingNotificationBuilderMethod(context, this.ongoingNotificationBuilder);
        runScheduledUSSD(context, intent);
        notificationChannelSchedule();
        this.ongoingNotificationBuilderMethod.notificationBuliderMethod(intent2);
    }

    private void runScheduledUSSD(Context context, Intent intent) {
        Log.d("INTENT_RECEIVED", "intent " + intent.getExtras());
        Bundle extras = intent.getExtras();
        if (extras != null) {
            int i = extras.getInt("scheduleId");
            REPEATING_INTERVAL = extras.getLong("repeatingInterval");
            this.ussd_repeating = extras.getInt("ussdRepeating");
            this.calendar = Calendar.getInstance();
            this.calendar.setTimeInMillis(extras.getLong("scheduledTime"));
            Intent intent2 = new Intent(context, (Class<?>) RunScheduledUSSDService.class);
            intent2.putExtra("scheduleId", i);
            this.pendingIntent = PendingIntent.getBroadcast(context, i, intent2, Build.VERSION.SDK_INT >= 33 ? 33554432 : 1073741824);
            this.am = (AlarmManager) context.getSystemService(NotificationCompat.CATEGORY_ALARM);
            Log.d("AlarmNext", "currentCalendar " + this.calendar.getTime());
            int i2 = this.ussd_repeating;
            if (i2 == 1) {
                this.am.setInexactRepeating(0, this.calendar.getTimeInMillis(), REPEATING_INTERVAL, this.pendingIntent);
            } else if (i2 == 0) {
                this.am.setExact(0, this.calendar.getTimeInMillis(), this.pendingIntent);
            }
        }
    }

    private void notificationChannelSchedule() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationChannel channel = new NotificationChannel("SCHEDULED_USSD_ONGOING_CHANNEL", "Persistent notification", 4);
        channel.setDescription("Monitors ongoing notification for scheduled USSD transaction");
        ((NotificationManager) this.context.getSystemService(NotificationManager.class)).createNotificationChannel(channel);
        this.ongoingNotificationBuilder.setChannelId("SCHEDULED_USSD_ONGOING_CHANNEL");
    }

}
