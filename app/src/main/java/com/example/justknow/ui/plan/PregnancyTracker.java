package com.example.justknow.ui.plan;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Pregnancy week counter based on the first day of the last menstrual period (LMP).
 * Standard rule: due date = LMP + 280 days (40 weeks).
 */
public final class PregnancyTracker {

    private static final String PREFS = "pregnancy";
    private static final String KEY_LMP = "lmp";
    public static final int WEEKLY_ALARM_ID = 777;
    public static final Locale BN = new Locale("bn", "BD");

    private PregnancyTracker() {
    }

    public static long getLmp(Context ctx) {
        return prefs(ctx).getLong(KEY_LMP, 0);
    }

    public static void setLmp(Context ctx, long lmp) {
        prefs(ctx).edit().putLong(KEY_LMP, lmp).apply();
        scheduleWeekly(ctx);
    }

    /** Days since LMP (0 on the first day). */
    public static int daysPregnant(long lmp) {
        return (int) TimeUnit.MILLISECONDS.toDays(startOfToday() - startOfDay(lmp));
    }

    public static long dueDate(long lmp) {
        return startOfDay(lmp) + TimeUnit.DAYS.toMillis(280);
    }

    public static String trimester(int week) {
        if (week < 13) return "প্রথম ত্রৈমাসিক";
        if (week < 27) return "দ্বিতীয় ত্রৈমাসিক";
        return "তৃতীয় ত্রৈমাসিক";
    }

    /** Common "baby is the size of a ..." comparison, by week (rough guide only). */
    private static final String[][] SIZES = {
            // {from week, emoji, Bangla name in possessive form}
            {"4", "🌱", "একটি পোস্ত দানার"},
            {"5", "🌱", "একটি তিলের দানার"},
            {"6", "🫘", "একটি মসুর ডালের দানার"},
            {"7", "🫐", "একটি জামের বিচির"},
            {"8", "🫘", "একটি রাজমা দানার"},
            {"9", "🍇", "একটি আঙুরের"},
            {"10", "🍓", "একটি স্ট্রবেরির"},
            {"12", "🍋", "একটি লেবুর"},
            {"14", "🍑", "একটি পিচ ফলের"},
            {"15", "🍎", "একটি আপেলের"},
            {"16", "🥑", "একটি অ্যাভোকাডোর"},
            {"17", "🍐", "একটি নাশপাতির"},
            {"18", "🫑", "একটি ক্যাপসিকামের"},
            {"19", "🥭", "একটি আমের"},
            {"20", "🍌", "একটি কলার"},
            {"21", "🥕", "একটি গাজরের"},
            {"23", "🍈", "একটি পেঁপের"},
            {"24", "🌽", "একটি ভুট্টার"},
            {"26", "🥦", "একটি ফুলকপির"},
            {"28", "🍆", "একটি বড় বেগুনের"},
            {"30", "🥬", "একটি বাঁধাকপির"},
            {"31", "🥥", "একটি নারকেলের"},
            {"33", "🍍", "একটি আনারসের"},
            {"35", "🍈", "একটি বাঙ্গির"},
            {"37", "🎃", "একটি মিষ্টি কুমড়ার"},
            {"39", "🍉", "একটি তরমুজের"},
    };

    /** e.g. "🥭 আপনার শিশু এখন প্রায় একটি আমের সমান" style text, or null before week 4. */
    public static String babySize(int week) {
        String[] match = null;
        for (String[] row : SIZES) if (week >= Integer.parseInt(row[0])) match = row;
        if (match == null) return null;
        return match[1] + "  আপনার শিশু এখন প্রায় " + match[2] + " সমান";
    }

    public static String bn(int n) {
        return String.format(BN, "%d", n);
    }

    /** Weekly notification at 10 am on the same weekday as the LMP. */
    public static void scheduleWeekly(Context ctx) {
        long lmp = getLmp(ctx);
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(ctx, ReminderBroadcast.class).putExtra("id", WEEKLY_ALARM_ID);
        PendingIntent pi = PendingIntent.getBroadcast(ctx, WEEKLY_ALARM_ID, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        am.cancel(pi);
        if (lmp == 0 || daysPregnant(lmp) > 294) return; // not set, or past 42 weeks

        long first = startOfDay(lmp) + TimeUnit.HOURS.toMillis(10);
        long week = AlarmManager.INTERVAL_DAY * 7;
        while (first <= System.currentTimeMillis()) first += week;
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, first, week, pi);
    }

    private static long startOfToday() {
        return startOfDay(System.currentTimeMillis());
    }

    private static long startOfDay(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
