package com.example.justknow.ui.plan;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Alarms are cleared when the phone restarts; this sets all saved reminders again. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            Reminder.rescheduleAll(context);
            PregnancyTracker.scheduleWeekly(context);
        }
    }
}
