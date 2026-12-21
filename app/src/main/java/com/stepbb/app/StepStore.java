package com.stepbb.app;

import android.content.Context;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class StepStore {

    private static final String PREFS = "stepbb_prefs";
    private static final String KEY_GOAL = "daily_goal";
    private static final String KEY_SENSITIVITY = "sensitivity"; // low, normal, high
    private static final String KEY_POWER_MODE = "power_mode";   // eco, balanced
    private static final String KEY_TRACKING = "tracking_enabled";

    private final SharedPreferences prefs;

    public StepStore(Context ctx) {
        this.prefs = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static String todayKey() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public static String dateKeyForOffset(int daysAgo) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.getTime());
    }

    public int getSteps(String dateKey) {
        return prefs.getInt("steps_" + dateKey, 0);
    }

    public int getTodaySteps() {
        return getSteps(todayKey());
    }

    public void setSteps(String dateKey, int count) {
        prefs().edit().putInt("steps_" + dateKey, Math.max(0, count)).commit();
    }

    public int incrementToday() {
        String key = todayKey();
        int next = getSteps(key) + 1;
        setSteps(key, next);
        return next;
    }

    public int getDailyGoal() {
        return prefs.getInt(KEY_GOAL, 8000);
    }

    public void setDailyGoal(int goal) {
        prefs.edit().putInt(KEY_GOAL, Math.max(1000, goal)).commit();
    }

    public String getSensitivity() {
        return prefs.getString(KEY_SENSITIVITY, "normal");
    }

    public void setSensitivity(String s) {
        prefs.edit().putString(KEY_SENSITIVITY, s).commit();
    }

    public String getPowerMode() {
        return prefs.getString(KEY_POWER_MODE, "eco");
    }

    public void setPowerMode(String m) {
        prefs.edit().putString(KEY_POWER_MODE, m).commit();
    }

    public boolean isTrackingEnabled() {
        return prefs.getBoolean(KEY_TRACKING, true);
    }

    public void setTrackingEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_TRACKING, enabled).commit();
    }

    private SharedPreferences prefs() {
        return prefs;
    }
}
