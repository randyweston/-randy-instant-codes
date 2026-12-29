package com.jbntech.automatu.service;

import android.app.NotificationManager;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.service.notification.StatusBarNotification;
import androidx.core.app.NotificationCompat;
import com.jbntech.automatu.R;
import com.jbntech.automatu.repository.TransactionHistoryRepository;
import java.util.Date;

/* JADX INFO: loaded from: classes3.dex */
public class NotificationBuilderMethod {
    private static final String USSD_NOTIFICATION_CHANNEL = "USSD_NOTIFICATION_CHANNEL";
    private static final String TRANSACTION_NOTIFICATION_TAG = "transaction-history";
    private static final int TRANSACTION_NOTIFICATION_ID = 1;
    private final Context context;
    private NotificationCompat.Builder notificationBuilder;

    public NotificationBuilderMethod(Context context, NotificationCompat.Builder notificationBuilder) {
        this.context = context;
        this.notificationBuilder = notificationBuilder;
    }

    public static void refreshTransactionNotificationNumber(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        int transactionCount = new TransactionHistoryRepository().countTransactions();
        for (StatusBarNotification activeNotification : notificationManager.getActiveNotifications()) {
            if (TRANSACTION_NOTIFICATION_TAG.equals(activeNotification.getTag())
                    && USSD_NOTIFICATION_CHANNEL.equals(activeNotification.getNotification().getChannelId())) {
                Notification updatedNotification = Notification.Builder.recoverBuilder(context, activeNotification.getNotification())
                        .setNumber(transactionCount)
                        .build();
                notificationManager.notify(TRANSACTION_NOTIFICATION_TAG, TRANSACTION_NOTIFICATION_ID, updatedNotification);
                return;
            }
        }
    }

    public void notificationBuilderMethod(Intent intent, String notification_title, String notification_detail) {
        int time = (int) ((new Date().getTime() / 1000) % 2147483647L);
        int transactionCount = intent.getIntExtra("transactionCount", 0);
        PendingIntent activity = PendingIntent.getActivity(this.context, time, intent, 33554432);
        this.notificationBuilder.setContentTitle(notification_title);
        this.notificationBuilder.setContentText(notification_detail);
        this.notificationBuilder.setStyle(new NotificationCompat.BigTextStyle().bigText(notification_detail));
        this.notificationBuilder.setPriority(2);
        this.notificationBuilder.setSmallIcon(R.mipmap.ic_launcher);
        this.notificationBuilder.setLargeIcon(BitmapFactory.decodeResource(this.context.getResources(), R.mipmap.ic_launcher_round));
        this.notificationBuilder.setDefaults(1);
        this.notificationBuilder.setAutoCancel(true);
        this.notificationBuilder.setNumber(transactionCount);
        this.notificationBuilder.setContentIntent(activity);
        NotificationManager notificationManager = (NotificationManager) this.context.getSystemService("notification");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            for (StatusBarNotification activeNotification : notificationManager.getActiveNotifications()) {
                if (USSD_NOTIFICATION_CHANNEL.equals(activeNotification.getNotification().getChannelId())) {
                    notificationManager.cancel(activeNotification.getTag(), activeNotification.getId());
                }
            }
        }
        notificationManager.notify(TRANSACTION_NOTIFICATION_TAG, TRANSACTION_NOTIFICATION_ID, this.notificationBuilder.build());
    }
}
