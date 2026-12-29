package com.jbntech.automatu.service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import com.jbntech.automatu.globalm.CustomMethods;

/* JADX INFO: loaded from: classes3.dex */
public class RestartAllScheduledService extends BroadcastReceiver {
    private static final String TAG = "BOOT_SERVICE";

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if ("android.intent.action.BOOT_COMPLETED".equals(intent.getAction())) {
            Log.e(TAG, "Boot Complete " + intent);
            new CustomMethods(context).getAllScheduledAlarms();
        } else {
            Log.e(TAG, "Received unexpected intent " + intent);
        }
    }
}
