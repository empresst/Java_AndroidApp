package com.example.justknow.ui.plan;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.justknow.R;

import java.util.Calendar;

/** Shows the notification when a reminder is due. */
public class ReminderBroadcast extends BroadcastReceiver {

    private static final String CHANNEL = "reminders";

    @Override
    public void onReceive(Context context, Intent intent) {
        int id = intent.getIntExtra("id", -1);
        if (id == PregnancyTracker.WEEKLY_ALARM_ID) {
            long lmp = PregnancyTracker.getLmp(context);
            if (lmp == 0) return;
            int week = PregnancyTracker.daysPregnant(lmp) / 7;
            notify(context, id, "🤰 আপনি এখন " + PregnancyTracker.bn(week) + " সপ্তাহের গর্ভবতী",
                    "হ্যালো মা! " + PregnancyTracker.trimester(week) + " চলছে। নিজের যত্ন নিন।");
            return;
        }

        Reminder r = Reminder.find(context, id);
        if (r == null) return;

        if (Reminder.WATER.equals(r.type)) {
            int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
            if (hour < 7 || hour >= 22) return; // no water reminders at night
        }

        notify(context, r.id, r.title(), "হ্যালো মা! আপনার যত্ন নিন।");

        if (Reminder.CHECKUP.equals(r.type)) Reminder.remove(context, r.id); // one-time
    }

    private static void notify(Context context, int id, String title, String text) {
        createChannel(context);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.pregnant1)
                .setContentTitle(title)
                .setContentText(text)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH);
        try {
            NotificationManagerCompat.from(context).notify(id, builder.build());
        } catch (SecurityException ignored) {
            // Notifications not allowed by the user.
        }
    }

    static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL, "রিমাইন্ডার",
                    NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("পানি, ওষুধ ও চেকআপের রিমাইন্ডার");
            context.getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }
}
