package com.jbntech.automatu.service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import com.jbntech.automatu.repository.ScheduledUssdRepository;
import com.jbntech.automatu.room.entities.ScheduledUssdEntity;
import com.jbntech.automatu.R;
import com.jbntech.automatu.globalm.CustomMethods;
import com.jbntech.automatu.ussd.UssdInteractions;

/* JADX INFO: loaded from: classes3.dex */
public class RunScheduledUSSDService extends BroadcastReceiver {
    private CustomMethods customMethods;
    private ScheduledUssdRepository schedules;
    private int scheduleId;
    private UssdInteractions ussdInteractions;

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        this.customMethods = new CustomMethods(context);
        this.ussdInteractions = new UssdInteractions(context.getApplicationContext());
        this.schedules = new ScheduledUssdRepository();
        runScheduledUSSD(context, intent);
    }

    private void runScheduledUSSD(Context context, Intent intent) {
        Bundle extras = intent.getExtras();
        if (extras != null) {
            this.scheduleId = extras.getInt("scheduleId");
            queryUSSDFromDb();
        }
    }

    private void queryUSSDFromDb() {
        ScheduledUssdEntity schedule = this.schedules.findOneById(this.scheduleId);
        if (schedule == null) return;
        int sim = schedule.getDefaultSim() >= 0 ? schedule.getDefaultSim() : 0;
        this.ussdInteractions.runUSSD(sim, schedule.getUssdShortCode(),
                this.customMethods.optionsArray(schedule.getUssdOptions()), schedule.getUssdName(), true);
        String intervalName = schedule.getRepeatingInterval();
        if (schedule.getRepeating() == 1 && intervalName != null) {
            long interval = intervalName.equalsIgnoreCase(contextString(R.string.daily)) ? CustomMethods.TIME_DAILY
                    : intervalName.equalsIgnoreCase(contextString(R.string.weekly)) ? CustomMethods.TIME_WEEKLY
                    : intervalName.equalsIgnoreCase(contextString(R.string.monthly)) ? CustomMethods.TIME_MONTHLY : 0L;
            if (interval > 0L) {
                long previous;
                try {
                    previous = Long.parseLong(schedule.getNextScheduledDate());
                } catch (RuntimeException invalidDate) {
                    previous = System.currentTimeMillis();
                }
                long next = Math.max(System.currentTimeMillis(), previous) + interval;
                schedule.setNextScheduledDate(String.valueOf(next));
                this.schedules.updateOne(schedule);
            }
        }
    }

    private String contextString(int resourceId) {
        return com.jbntech.automatu.MyApplication.getContext().getString(resourceId);
    }
}
