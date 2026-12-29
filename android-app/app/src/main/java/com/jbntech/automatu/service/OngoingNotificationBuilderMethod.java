package com.jbntech.automatu.service;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.jbntech.automatu.R;

/* JADX INFO: loaded from: classes3.dex */
public class OngoingNotificationBuilderMethod {
    private final Context context;
    private NotificationCompat.Builder ongoingNotificationBulder;

    public OngoingNotificationBuilderMethod(Context context, NotificationCompat.Builder ongoingNotificationBulder) {
        this.context = context;
        this.ongoingNotificationBulder = ongoingNotificationBulder;
    }

    public void notificationBuliderMethod(Intent intent) {
        PendingIntent activity = PendingIntent.getActivity(this.context, 100099, intent, Build.VERSION.SDK_INT >= 33 ? 33554432 : 134217728);
        this.ongoingNotificationBulder.setContentTitle("Automatu");
        this.ongoingNotificationBulder.setContentText("Scheduled USSD service active");
        this.ongoingNotificationBulder.setPriority(2);
        this.ongoingNotificationBulder.setSmallIcon(R.mipmap.ic_launcher);
        this.ongoingNotificationBulder.setLargeIcon(BitmapFactory.decodeResource(this.context.getResources(), R.mipmap.ic_launcher_round));
        this.ongoingNotificationBulder.setAutoCancel(false);
        this.ongoingNotificationBulder.setContentIntent(activity);
        this.ongoingNotificationBulder.setOngoing(true);
        ((NotificationManager) this.context.getSystemService("notification")).notify(100099, this.ongoingNotificationBulder.build());
    }
}
