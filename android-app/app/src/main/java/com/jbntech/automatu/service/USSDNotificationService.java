package com.jbntech.automatu.service;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.jbntech.automatu.R;
import com.jbntech.automatu.repository.TransactionHistoryRepository;
import com.jbntech.automatu.ui.HistoryTransactionActivity;

/* JADX INFO: loaded from: classes3.dex */
public class USSDNotificationService extends BroadcastReceiver {
    private Context context;
    private NotificationBuilderMethod nbm;
    private final String CHANNEL_USSD_NOTIF_ID = "USSD_NOTIFICATION_CHANNEL";
    private NotificationCompat.Builder notificationBuilder = null;

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        this.context = context;
        Intent intent2 = new Intent(context, (Class<?>) HistoryTransactionActivity.class);
        String stringExtra = intent.getStringExtra("notificationTitle");
        String stringExtra2 = intent.getStringExtra("notificationMessage");
        int transactionCount = new TransactionHistoryRepository().countTransactions();
        intent2.putExtra("transactionCount", transactionCount);
        this.notificationBuilder = new NotificationCompat.Builder(context, "USSD_NOTIFICATION_CHANNEL");
        this.nbm = new NotificationBuilderMethod(context, this.notificationBuilder);
        notificationChannelSchedule();
        this.nbm.notificationBuilderMethod(intent2, stringExtra, stringExtra2);
    }

    private void notificationChannelSchedule() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationChannel channel = new NotificationChannel("USSD_NOTIFICATION_CHANNEL", this.context.getString(R.string.ussd_channel_title), 4);
        channel.setDescription(this.context.getString(R.string.ussd_channel_desc));
        ((NotificationManager) this.context.getSystemService(NotificationManager.class)).createNotificationChannel(channel);
        this.notificationBuilder.setChannelId("USSD_NOTIFICATION_CHANNEL");
    }

}
