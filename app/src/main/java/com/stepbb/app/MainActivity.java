package com.stepbb.app;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.ForegroundColorSpan;
import android.text.style.MetricAffectingSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends Activity {

    private StepStore store;
    private LinearLayout dayStrip;
    private TextView tvEyebrow;
    private TextView tvStreak;
    private TextView tvSteps;
    private FrameLayout progressTrack;
    private View progressFill;
    private TextView tvMetaLeft;
    private TextView tvMetaRight;
    private TextView tvAvg;
    private TextView btnTrends;
    private TextView btnSettings;

    private int selectedDaysAgo = 0; // 0 = today, 6 = 6 days ago

    private static class CustomTypefaceSpan extends MetricAffectingSpan {
        private final Typeface tf;
        CustomTypefaceSpan(Typeface tf) { this.tf = tf; }
        @Override
        public void updateDrawState(TextPaint ds) { ds.setTypeface(tf); }
        @Override
        public void updateMeasureState(TextPaint paint) { paint.setTypeface(tf); }
    }

    private final BroadcastReceiver stepReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            renderSelectedDay();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        store = new StepStore(this);
        dayStrip = (LinearLayout) findViewById(R.id.dayStrip);
        tvEyebrow = (TextView) findViewById(R.id.tvEyebrow);
        tvStreak = (TextView) findViewById(R.id.tvStreak);
        tvSteps = (TextView) findViewById(R.id.tvSteps);
        progressTrack = (FrameLayout) findViewById(R.id.progressTrack);
        progressFill = findViewById(R.id.progressFill);
        tvMetaLeft = (TextView) findViewById(R.id.tvMetaLeft);
        tvMetaRight = (TextView) findViewById(R.id.tvMetaRight);
        tvAvg = (TextView) findViewById(R.id.tvAvg);
        btnTrends = (TextView) findViewById(R.id.btnTrends);
        btnSettings = (TextView) findViewById(R.id.btnSettings);

        tvEyebrow.setTypeface(FontHelper.bold(this));
        tvStreak.setTypeface(FontHelper.bold(this));
        tvSteps.setTypeface(FontHelper.black(this));
        tvMetaLeft.setTypeface(FontHelper.semibold(this));
        tvMetaRight.setTypeface(FontHelper.semibold(this));
        tvAvg.setTypeface(FontHelper.semibold(this));
        btnTrends.setTypeface(FontHelper.bold(this));
        btnSettings.setTypeface(FontHelper.bold(this));

        tvStreak.setBackgroundDrawable(makeRounded(Color.parseColor("#EFECE5"), dp(99)));
        btnTrends.setBackgroundDrawable(makeRounded(Color.parseColor("#EFECE5"), dp(10)));
        btnTrends.setTextColor(Color.parseColor("#18181B"));
        btnSettings.setBackgroundDrawable(makeRounded(Color.parseColor("#EFECE5"), dp(10)));
        btnSettings.setTextColor(Color.parseColor("#18181B"));
        progressTrack.setBackgroundDrawable(makeRounded(Color.parseColor("#E7E5DF"), dp(3)));
        progressFill.setBackgroundDrawable(makeRounded(Color.parseColor("#2563EB"), dp(3)));

        View.OnClickListener openTrends = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, TrendsActivity.class));
            }
        };
        tvStreak.setOnClickListener(openTrends);
        btnTrends.setOnClickListener(openTrends);

        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SettingsActivity.class));
            }
        });

        buildDayStrip();
        renderSelectedDay();
        DailyRecapScheduler.schedule(this);
        DailyRecapScheduler.scheduleMidnightReset(this);

        // Always-On: automatically start counting unless paused in Settings
        if (store.isTrackingEnabled()) {
            Intent s = new Intent(this, StepService.class);
            s.setAction(StepService.ACTION_START);
            startService(s);
        }
    }

    private void buildDayStrip() {
        dayStrip.removeAllViews();
        Typeface semibold = FontHelper.semibold(this);
        Typeface bold = FontHelper.bold(this);
        SimpleDateFormat dayLetterFmt = new SimpleDateFormat("EEEEE", Locale.US);
        SimpleDateFormat dayNumFmt = new SimpleDateFormat("d", Locale.US);

        for (int i = 6; i >= 0; i--) {
            final int daysAgo = i;
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, -daysAgo);

            boolean isSelected = (daysAgo == selectedDaysAgo);

            LinearLayout cell = new LinearLayout(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(dp(2), 0, dp(2), 0);
            cell.setLayoutParams(lp);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER);
            cell.setPadding(0, dp(7), 0, dp(7));

            if (isSelected) {
                cell.setBackgroundDrawable(makeRounded(Color.parseColor("#18181B"), dp(10)));
            } else {
                cell.setBackgroundDrawable(null);
            }

            String letter = dayLetterFmt.format(cal.getTime()).toUpperCase(Locale.US);
            if (letter.length() > 1) letter = letter.substring(0, 1);

            TextView tvW = new TextView(this);
            tvW.setText(letter);
            tvW.setTypeface(semibold);
            tvW.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
            tvW.setTextColor(isSelected ? Color.parseColor("#FAF9F6") : Color.parseColor("#8A867D"));
            tvW.setGravity(Gravity.CENTER);

            TextView tvN = new TextView(this);
            tvN.setText(dayNumFmt.format(cal.getTime()));
            tvN.setTypeface(bold);
            tvN.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            tvN.setTextColor(isSelected ? Color.parseColor("#FAF9F6") : Color.parseColor("#27272A"));
            tvN.setGravity(Gravity.CENTER);
            tvN.setPadding(0, dp(2), 0, 0);

            cell.addView(tvW);
            cell.addView(tvN);
            cell.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectedDaysAgo = daysAgo;
                    buildDayStrip();
                    renderSelectedDay();
                }
            });

            dayStrip.addView(cell);
        }
    }

    private void renderSelectedDay() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -selectedDaysAgo);
        String key = StepStore.dateKeyForOffset(selectedDaysAgo);
        int steps = store.getSteps(key);
        int goal = store.getDailyGoal();
        int pct = Math.min(100, Math.round((steps * 100f) / Math.max(1, goal)));

        String dayLabel = new SimpleDateFormat("EEEE · MMM d", Locale.US).format(cal.getTime()).toUpperCase(Locale.US);
        if (selectedDaysAgo == 0) {
            dayLabel = "TODAY · " + new SimpleDateFormat("MMM d", Locale.US).format(cal.getTime()).toUpperCase(Locale.US);
        }

        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.US);
        tvEyebrow.setText(dayLabel);
        tvStreak.setText(store.getCurrentStreak() + "d streak");
        tvSteps.setText(nf.format(steps));

        double distKm = (steps * store.getStrideMeters()) / 1000.0;
        int kcal = Math.round(steps * store.getKcalPerStep());
        int mins = store.getActiveMinutes(key);
        tvMetaLeft.setText(String.format(Locale.US, "%.1f km · %d kcal · %dm", distKm, kcal, mins));
        tvMetaRight.setText(pct + "% of " + nf.format(goal));

        // 7-day average
        int total7 = 0;
        for (int i = 0; i < 7; i++) {
            total7 += store.getSteps(StepStore.dateKeyForOffset(i));
        }
        int avg7 = Math.round(total7 / 7f);
        String prefix = store.isTrackingEnabled() ? "7-day avg: " : "Paused · avg: ";
        String avgNum = nf.format(avg7);
        SpannableString span = new SpannableString(prefix + avgNum);
        span.setSpan(new ForegroundColorSpan(Color.parseColor("#18181B")), prefix.length(), span.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        span.setSpan(new CustomTypefaceSpan(FontHelper.bold(this)), prefix.length(), span.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        tvAvg.setText(span);

        final int finalPct = pct;
        progressTrack.post(new Runnable() {
            @Override
            public void run() {
                int totalW = progressTrack.getWidth();
                if (totalW > 0) {
                    ViewGroup.LayoutParams lp = progressFill.getLayoutParams();
                    lp.width = (int) (totalW * (finalPct / 100f));
                    progressFill.setLayoutParams(lp);
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerReceiver(stepReceiver, new IntentFilter(StepService.ACTION_STEP_UPDATE));
        buildDayStrip();
        renderSelectedDay();
        DailyRecapScheduler.schedule(this);
        DailyRecapScheduler.scheduleMidnightReset(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        store.backupNow();
        try {
            unregisterReceiver(stepReceiver);
        } catch (Exception ignored) {}
    }

    private GradientDrawable makeRounded(int color, int radiusPx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(radiusPx);
        return gd;
    }

    private int dp(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}
