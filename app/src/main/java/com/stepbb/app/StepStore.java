package com.stepbb.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Environment;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

public class StepStore {

    private static final String PREFS = "stepbb_prefs";
    private static final String KEY_GOAL = "daily_goal";
    private static final String KEY_SENSITIVITY = "sensitivity"; // low, normal, high
    private static final String KEY_POWER_MODE = "power_mode";   // eco, balanced
    private static final String KEY_TRACKING = "tracking_enabled";
    private static final String KEY_RECAP_ENABLED = "recap_enabled";
    private static final String KEY_RECAP_HOUR = "recap_hour";
    private static final String KEY_RECAP_MINUTE = "recap_minute";
    private static final String BACKUP_FILE = "stepbb_backup.json";

    private static long lastBackupMs = 0L;
    private static boolean restoredChecked = false;

    private final SharedPreferences prefs;

    public StepStore(Context ctx) {
        this.prefs = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (!restoredChecked) {
            restoredChecked = true;
            restoreFromBackupIfNeeded();
        }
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
        prefs.edit().putInt("steps_" + dateKey, Math.max(0, count)).commit();
        backupNow();
    }

    public int incrementToday() {
        String key = todayKey();
        int next = getSteps(key) + 1;
        prefs.edit().putInt("steps_" + key, next).commit();
        long now = System.currentTimeMillis();
        if (next % 10 == 0 || now - lastBackupMs > 15000L) {
            backupNow();
        }
        return next;
    }

    public int getDailyGoal() {
        return prefs.getInt(KEY_GOAL, 8000);
    }

    public void setDailyGoal(int goal) {
        prefs.edit().putInt(KEY_GOAL, Math.max(1000, goal)).commit();
        backupNow();
    }

    public String getSensitivity() {
        return prefs.getString(KEY_SENSITIVITY, "normal");
    }

    public void setSensitivity(String s) {
        prefs.edit().putString(KEY_SENSITIVITY, s).commit();
        backupNow();
    }

    public String getPowerMode() {
        return prefs.getString(KEY_POWER_MODE, "eco");
    }

    public void setPowerMode(String m) {
        prefs.edit().putString(KEY_POWER_MODE, m).commit();
        backupNow();
    }

    public boolean isTrackingEnabled() {
        return prefs.getBoolean(KEY_TRACKING, true);
    }

    public void setTrackingEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_TRACKING, enabled).commit();
        backupNow();
    }

    public boolean isRecapEnabled() {
        return prefs.getBoolean(KEY_RECAP_ENABLED, true);
    }

    public void setRecapEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_RECAP_ENABLED, enabled).commit();
        backupNow();
    }

    public int getRecapHour() {
        return prefs.getInt(KEY_RECAP_HOUR, 21);
    }

    public int getRecapMinute() {
        return prefs.getInt(KEY_RECAP_MINUTE, 0);
    }

    public void setRecapTime(int hour, int minute) {
        prefs.edit()
                .putInt(KEY_RECAP_HOUR, hour)
                .putInt(KEY_RECAP_MINUTE, minute)
                .commit();
        backupNow();
    }

    public String getLastBackupLabel() {
        if (lastBackupMs <= 0L) {
            File phoneRoot = Environment.getExternalStorageDirectory();
            if (phoneRoot != null) {
                File f = new File(new File(phoneRoot, "StepBB"), BACKUP_FILE);
                if (f.exists()) {
                    return "Saved · " + new SimpleDateFormat("HH:mm", Locale.US).format(new Date(f.lastModified()));
                }
            }
            return "Not backed up yet";
        }
        return "Saved · " + new SimpleDateFormat("HH:mm", Locale.US).format(new Date(lastBackupMs));
    }

    public void backupNow() {
        lastBackupMs = System.currentTimeMillis();
        try {
            JSONObject root = new JSONObject();
            root.put(KEY_GOAL, getDailyGoal());
            root.put(KEY_SENSITIVITY, getSensitivity());
            root.put(KEY_POWER_MODE, getPowerMode());
            root.put(KEY_TRACKING, isTrackingEnabled());
            root.put(KEY_RECAP_ENABLED, isRecapEnabled());
            root.put(KEY_RECAP_HOUR, getRecapHour());
            root.put(KEY_RECAP_MINUTE, getRecapMinute());
            root.put("updatedAt", lastBackupMs);

            JSONObject days = new JSONObject();
            Map<String, ?> all = prefs.getAll();
            for (Map.Entry<String, ?> entry : all.entrySet()) {
                String k = entry.getKey();
                if (k != null && k.startsWith("steps_") && entry.getValue() instanceof Integer) {
                    days.put(k, (Integer) entry.getValue());
                }
            }
            root.put("days", days);

            String payload = root.toString(2);
            for (File dir : getBackupDirs()) {
                if (dir == null) continue;
                if (!dir.exists() && !dir.mkdirs()) continue;
                if (!dir.canWrite()) continue;
                File tmp = new File(dir, BACKUP_FILE + ".tmp");
                File target = new File(dir, BACKUP_FILE);
                FileWriter fw = new FileWriter(tmp);
                fw.write(payload);
                fw.flush();
                fw.close();
                if (target.exists()) target.delete();
                tmp.renameTo(target);
            }
        } catch (Exception ignored) {}
    }

    public void restoreFromBackupIfNeeded() {
        try {
            JSONObject best = null;
            long bestTime = -1L;
            for (File dir : getBackupDirs()) {
                if (dir == null) continue;
                File f = new File(dir, BACKUP_FILE);
                if (!f.exists() || !f.isFile()) continue;
                try {
                    BufferedReader br = new BufferedReader(new FileReader(f));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    br.close();
                    JSONObject obj = new JSONObject(sb.toString());
                    long t = obj.optLong("updatedAt", f.lastModified());
                    if (t > bestTime) {
                        bestTime = t;
                        best = obj;
                    }
                } catch (Exception ignored) {}
            }
            if (best == null) return;

            SharedPreferences.Editor ed = prefs.edit();
            if (!prefs.contains(KEY_GOAL) && best.has(KEY_GOAL)) {
                ed.putInt(KEY_GOAL, Math.max(1000, best.optInt(KEY_GOAL, 8000)));
            }
            if (!prefs.contains(KEY_SENSITIVITY) && best.has(KEY_SENSITIVITY)) {
                ed.putString(KEY_SENSITIVITY, best.optString(KEY_SENSITIVITY, "normal"));
            }
            if (!prefs.contains(KEY_POWER_MODE) && best.has(KEY_POWER_MODE)) {
                ed.putString(KEY_POWER_MODE, best.optString(KEY_POWER_MODE, "eco"));
            }
            if (!prefs.contains(KEY_TRACKING) && best.has(KEY_TRACKING)) {
                ed.putBoolean(KEY_TRACKING, best.optBoolean(KEY_TRACKING, true));
            }
            if (!prefs.contains(KEY_RECAP_ENABLED) && best.has(KEY_RECAP_ENABLED)) {
                ed.putBoolean(KEY_RECAP_ENABLED, best.optBoolean(KEY_RECAP_ENABLED, true));
            }
            if (!prefs.contains(KEY_RECAP_HOUR) && best.has(KEY_RECAP_HOUR)) {
                ed.putInt(KEY_RECAP_HOUR, best.optInt(KEY_RECAP_HOUR, 21));
            }
            if (!prefs.contains(KEY_RECAP_MINUTE) && best.has(KEY_RECAP_MINUTE)) {
                ed.putInt(KEY_RECAP_MINUTE, best.optInt(KEY_RECAP_MINUTE, 0));
            }

            JSONObject days = best.optJSONObject("days");
            if (days != null) {
                Iterator<String> keys = days.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    if (k.startsWith("steps_")) {
                        int backupVal = days.optInt(k, 0);
                        int localVal = prefs.getInt(k, 0);
                        if (backupVal > localVal) {
                            ed.putInt(k, backupVal);
                        }
                    }
                }
            }
            ed.commit();
        } catch (Exception ignored) {}
    }

    private File[] getBackupDirs() {
        File phoneRoot = Environment.getExternalStorageDirectory();
        File phoneDir = phoneRoot != null ? new File(phoneRoot, "StepBB") : null;
        File sdDir = new File("/accounts/1000/removable/sdcard/StepBB");
        if (!sdDir.getParentFile().exists()) {
            sdDir = null;
        }
        return new File[] { phoneDir, sdDir };
    }
}
