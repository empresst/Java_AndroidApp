package com.example.justknow.ui.plan;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * A reminder saved on the phone, plus helpers to store and schedule reminders.
 * Water: repeats every {@code intervalHours} from {@code timeMillis}.
 * Medicine: repeats every day at the time of {@code timeMillis}.
 * Checkup: fires once at {@code timeMillis}.
 */
public class Reminder {

    public static final String WATER = "water";
    public static final String MEDICINE = "medicine";
    public static final String CHECKUP = "checkup";

    private static final String PREFS = "reminders";
    private static final String KEY = "list";
    private static final Locale BN = new Locale("bn", "BD");

    public int id;
    public String type;
    public String label;      // medicine name or checkup note
    public long timeMillis;   // first time it fires
    public int intervalHours; // water only

    // ---- text shown to the user ----

    public String title() {
        switch (type) {
            case WATER: return "💧 পানি পানের সময় হয়েছে";
            case MEDICINE: return "💊 ওষুধ খাওয়ার সময়: " + label;
            default: return "🩺 চেকআপের সময়" + (label.isEmpty() ? "" : ": " + label);
        }
    }

    public String description() {
        String time = new SimpleDateFormat("h:mm a", BN).format(new Date(timeMillis));
        switch (type) {
            case WATER: return "💧 পানি পান — " + time + " থেকে প্রতি " + bnNumber(intervalHours) + " ঘণ্টা পর পর";
            case MEDICINE: return "💊 " + label + " — প্রতিদিন " + time;
            default:
                String date = new SimpleDateFormat("d MMMM yyyy", BN).format(new Date(timeMillis));
                return "🩺 চেকআপ" + (label.isEmpty() ? "" : " (" + label + ")") + " — " + date + ", " + time;
        }
    }

    private static String bnNumber(int n) {
        return String.format(BN, "%d", n);
    }

    // ---- storage ----

    public static List<Reminder> loadAll(Context ctx) {
        List<Reminder> list = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs(ctx).getString(KEY, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Reminder r = new Reminder();
                r.id = o.getInt("id");
                r.type = o.getString("type");
                r.label = o.optString("label");
                r.timeMillis = o.getLong("time");
                r.intervalHours = o.optInt("interval", 0);
                list.add(r);
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    public static Reminder find(Context ctx, int id) {
        for (Reminder r : loadAll(ctx)) if (r.id == id) return r;
        return null;
    }

    private static void saveAll(Context ctx, List<Reminder> list) {
        JSONArray arr = new JSONArray();
        try {
            for (Reminder r : list) {
                arr.put(new JSONObject()
                        .put("id", r.id).put("type", r.type).put("label", r.label)
                        .put("time", r.timeMillis).put("interval", r.intervalHours));
            }
        } catch (JSONException ignored) {
        }
        prefs(ctx).edit().putString(KEY, arr.toString()).apply();
    }

    /** Saves a new reminder and schedules it. */
    public static void add(Context ctx, Reminder r) {
        List<Reminder> list = loadAll(ctx);
        r.id = (int) (System.currentTimeMillis() % Integer.MAX_VALUE);
        list.add(r);
        saveAll(ctx, list);
        schedule(ctx, r);
    }

    /** Cancels and deletes a reminder. */
    public static void remove(Context ctx, int id) {
        alarms(ctx).cancel(pending(ctx, id));
        List<Reminder> list = loadAll(ctx);
        for (int i = list.size() - 1; i >= 0; i--) if (list.get(i).id == id) list.remove(i);
        saveAll(ctx, list);
    }

    // ---- scheduling (inexact alarms: may arrive a few minutes late, but need no special permission) ----

    public static void schedule(Context ctx, Reminder r) {
        AlarmManager am = alarms(ctx);
        PendingIntent pi = pending(ctx, r.id);
        long now = System.currentTimeMillis();
        long first = r.timeMillis;

        if (CHECKUP.equals(r.type)) {
            if (first > now) am.set(AlarmManager.RTC_WAKEUP, first, pi);
            return;
        }
        long interval = WATER.equals(r.type)
                ? r.intervalHours * AlarmManager.INTERVAL_HOUR
                : AlarmManager.INTERVAL_DAY;
        while (first <= now) first += interval; // next upcoming time
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, first, interval, pi);
    }

    /** Alarms are cleared when the phone restarts, so they are set again from storage. */
    public static void rescheduleAll(Context ctx) {
        for (Reminder r : loadAll(ctx)) schedule(ctx, r);
    }

    private static PendingIntent pending(Context ctx, int id) {
        Intent intent = new Intent(ctx, ReminderBroadcast.class).putExtra("id", id);
        return PendingIntent.getBroadcast(ctx, id, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    private static AlarmManager alarms(Context ctx) {
        return (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
    }

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
