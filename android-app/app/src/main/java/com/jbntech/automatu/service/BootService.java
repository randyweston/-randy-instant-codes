package com.jbntech.automatu.service;

import android.app.IntentService;
import android.content.Intent;
import com.jbntech.automatu.globalm.CustomMethods;

/* JADX INFO: loaded from: classes3.dex */
public class BootService extends IntentService {
    public BootService(String name) {
        super(name);
    }

    public BootService() {
        super("");
    }

    @Override // android.app.IntentService
    protected void onHandleIntent(Intent intent) {
        new CustomMethods(getApplication()).getAllScheduledAlarms();
    }
}
