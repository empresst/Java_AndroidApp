package com.example.justknow.ui.plan;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.justknow.R;
import com.example.justknow.databinding.FragmentPlanBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Calendar;

/** Plan screen: water, medicine and checkup reminders. */
public class PlanFragment extends Fragment {

    private FragmentPlanBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentPlanBinding.inflate(inflater, container, false);
        ReminderBroadcast.createChannel(requireContext());

        binding.addWater.setOnClickListener(v -> addWater());
        binding.addMedicine.setOnClickListener(v -> addMedicine());
        binding.addCheckup.setOnClickListener(v -> addCheckup());
        binding.trackerSetDate.setOnClickListener(v -> pickLmp());
        showTracker();
        showList();
        return binding.getRoot();
    }

    // ---- pregnancy tracker ----

    private void pickLmp() {
        Calendar now = Calendar.getInstance();
        long saved = PregnancyTracker.getLmp(requireContext());
        Calendar start = Calendar.getInstance();
        if (saved != 0) start.setTimeInMillis(saved);
        DatePickerDialog dp = new DatePickerDialog(requireContext(), (view, y, m, d) -> {
            Calendar cal = Calendar.getInstance();
            cal.set(y, m, d, 0, 0, 0);
            PregnancyTracker.setLmp(requireContext(), cal.getTimeInMillis());
            showTracker();
        }, start.get(Calendar.YEAR), start.get(Calendar.MONTH), start.get(Calendar.DAY_OF_MONTH));
        dp.setTitle("শেষ মাসিকের প্রথম দিন");
        dp.getDatePicker().setMaxDate(now.getTimeInMillis());
        dp.getDatePicker().setMinDate(now.getTimeInMillis() - 300L * 24 * 60 * 60 * 1000);
        dp.show();
    }

    private void showTracker() {
        long lmp = PregnancyTracker.getLmp(requireContext());
        if (lmp == 0) {
            binding.trackerWeek.setText("আপনার সপ্তাহ জানুন");
            binding.trackerDetails.setText("শেষ মাসিকের প্রথম দিনের তারিখ দিন। আমরা আপনার গর্ভাবস্থার সপ্তাহ ও প্রসবের সম্ভাব্য তারিখ হিসাব করে দেবো, আর প্রতি সপ্তাহে মনে করিয়ে দেবো।");
            binding.trackerProgress.setVisibility(View.GONE);
            binding.trackerBaby.setVisibility(View.GONE);
            return;
        }
        int days = PregnancyTracker.daysPregnant(lmp);
        int week = days / 7, day = days % 7;
        int left = Math.max(0, 280 - days);
        String due = new java.text.SimpleDateFormat("d MMMM yyyy", PregnancyTracker.BN)
                .format(new java.util.Date(PregnancyTracker.dueDate(lmp)));

        binding.trackerWeek.setText(PregnancyTracker.bn(week) + " সপ্তাহ " + PregnancyTracker.bn(day) + " দিন");
        binding.trackerDetails.setText(PregnancyTracker.trimester(week)
                + "\nপ্রসবের সম্ভাব্য তারিখ: " + due
                + "\n" + (left > 0 ? "আর মাত্র " + PregnancyTracker.bn(left) + " দিন বাকি" : "প্রসবের সময় হয়ে গেছে, চিকিৎসকের সাথে যোগাযোগ রাখুন"));
        String baby = PregnancyTracker.babySize(week);
        binding.trackerBaby.setVisibility(baby == null ? View.GONE : View.VISIBLE);
        binding.trackerBaby.setText(baby);
        binding.trackerProgress.setVisibility(View.VISIBLE);
        binding.trackerProgress.setProgress(Math.min(days, 280));
        binding.trackerSetDate.setText("তারিখ বদলান");
    }

    // ---- reminders ----

    private void addWater() {
        String[] options = {"প্রতি ১ ঘণ্টা", "প্রতি ২ ঘণ্টা", "প্রতি ৩ ঘণ্টা"};
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("কত সময় পর পর মনে করাবো?")
                .setItems(options, (d, which) -> pickTime("কখন থেকে শুরু?", cal -> {
                    Reminder r = new Reminder();
                    r.type = Reminder.WATER;
                    r.label = "";
                    r.intervalHours = which + 1;
                    r.timeMillis = cal.getTimeInMillis();
                    save(r);
                }))
                .show();
    }

    private void addMedicine() {
        EditText name = new EditText(requireContext());
        name.setHint("ওষুধের নাম (যেমন: আয়রন ট্যাবলেট)");
        name.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        LinearLayout box = new LinearLayout(requireContext());
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(name, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("ওষুধের রিমাইন্ডার")
                .setView(box)
                .setPositiveButton("সময় বাছুন", (d, w) -> {
                    String label = name.getText().toString().trim();
                    if (label.isEmpty()) label = "ওষুধ";
                    final String medicine = label;
                    pickTime("প্রতিদিন কখন?", cal -> {
                        Reminder r = new Reminder();
                        r.type = Reminder.MEDICINE;
                        r.label = medicine;
                        r.timeMillis = cal.getTimeInMillis();
                        save(r);
                    });
                })
                .setNegativeButton("বাতিল", null)
                .show();
    }

    private void addCheckup() {
        Calendar now = Calendar.getInstance();
        DatePickerDialog dp = new DatePickerDialog(requireContext(), (view, y, m, d) -> {
            Calendar cal = Calendar.getInstance();
            cal.set(y, m, d);
            pickTime(cal, "চেকআপ কখন?", picked -> {
                if (picked.getTimeInMillis() <= System.currentTimeMillis()) {
                    Toast.makeText(getContext(), "ভবিষ্যতের সময় বাছুন", Toast.LENGTH_SHORT).show();
                    return;
                }
                Reminder r = new Reminder();
                r.type = Reminder.CHECKUP;
                r.label = "";
                r.timeMillis = picked.getTimeInMillis();
                save(r);
            });
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        dp.getDatePicker().setMinDate(now.getTimeInMillis() - 1000);
        dp.show();
    }

    private interface OnTime {
        void picked(Calendar cal);
    }

    private void pickTime(String title, OnTime callback) {
        pickTime(Calendar.getInstance(), title, callback);
    }

    /** Shows a time picker; the chosen time is applied to the given day. */
    private void pickTime(Calendar day, String title, OnTime callback) {
        Calendar now = Calendar.getInstance();
        TimePickerDialog tp = new TimePickerDialog(requireContext(), (view, h, min) -> {
            day.set(Calendar.HOUR_OF_DAY, h);
            day.set(Calendar.MINUTE, min);
            day.set(Calendar.SECOND, 0);
            day.set(Calendar.MILLISECOND, 0);
            callback.picked(day);
        }, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), false);
        tp.setTitle(title);
        tp.show();
    }

    private void save(Reminder r) {
        Reminder.add(requireContext(), r);
        Toast.makeText(getContext(), "রিমাইন্ডার সেট হয়েছে", Toast.LENGTH_SHORT).show();
        showList();
    }

    private void showList() {
        if (binding == null) return;
        LinearLayout list = binding.reminderList;
        list.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (Reminder r : Reminder.loadAll(requireContext())) {
            View row = inflater.inflate(R.layout.item_reminder, list, false);
            ((TextView) row.findViewById(R.id.reminderText)).setText(r.description());
            ImageButton delete = row.findViewById(R.id.reminderDelete);
            delete.setOnClickListener(v -> {
                Reminder.remove(requireContext(), r.id);
                showList();
            });
            list.addView(row);
        }
        binding.emptyReminders.setVisibility(list.getChildCount() == 0 ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
