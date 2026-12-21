package com.stepbb.app;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import java.text.NumberFormat;
import java.util.Locale;

public class StepService extends Service implements SensorEventListener, StepDetector.Listener {

    public static final String ACTION_START = "com.stepbb.app.START";
    public static final String ACTION_STOP = "com.stepbb.app.STOP";
    public static final String ACTION_REFRESH_SETTINGS = "com.stepbb.app.REFRESH_SETTINGS";
    public static final String ACTION_MIDNIGHT_REFRESH = "com.stepbb.app.MIDNIGHT_REFRESH";
    public static final String ACTION_STEP_UPDATE = "com.stepbb.app.STEP_UPDATE";
    public static final String EXTRA_STEPS = "steps";
    public static final String EXTRA_TRACKING = "tracking";

    private static final int NOTIF_ID = 4201;

    private StepStore store;
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private StepDetector detector;
    private PowerManager.WakeLock wakeLock;
    private boolean isTracking = false;
    private int lastNotifiedSteps = -1;
    private long lastStepWallMs = 0L;
    private long activeMsRemainder = 0L;

    @Override
    public void onCreate() {
        super.onCreate();
        store = new StepStore(this);
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }
        detector = new StepDetector(this);
        detector.setSensitivity(store.getSensitivity());
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent != null ? intent.getAction() : null;
        if (ACTION_STOP.equals(action)) {
            stopTracking();
            stopSelf();
            return START_NOT_STICKY;
        }
        if (ACTION_REFRESH_SETTINGS.equals(action) || ACTION_MIDNIGHT_REFRESH.equals(action)) {
            detector.setSensitivity(store.getSensitivity());
            if (isTracking) {
                if (ACTION_REFRESH_SETTINGS.equals(action)) {
                    reregisterSensor();
                }
                int today = store.getTodaySteps();
                lastNotifiedSteps = today;
                updateNotification(today);
                broadcastState(today, true);
            }
            return START_STICKY;
        }
        // Start tracking by default
        startTracking();
        return START_STICKY;
    }

    private void startTracking() {
        store.setTrackingEnabled(true);
        detector.setSensitivity(store.getSensitivity());
        if (isTracking) {
            updateNotification(store.getTodaySteps());
            broadcastState(store.getTodaySteps(), true);
            return;
        }

        if (accelerometer != null && sensorManager != null) {
            sensorManager.registerListener(this, accelerometer, getSensorDelay());
            isTracking = true;
            acquireWakeLock();
            int steps = store.getTodaySteps();
            lastNotifiedSteps = steps;
            startForeground(NOTIF_ID, buildNotification(steps));
            broadcastState(steps, true);
        }
    }

    private void reregisterSensor() {
        if (sensorManager == null || accelerometer == null) return;
        sensorManager.unregisterListener(this);
        sensorManager.registerListener(this, accelerometer, getSensorDelay());
    }

    private int getSensorDelay() {
        String mode = store.getPowerMode();
        if ("balanced".equals(mode)) {
            return SensorManager.SENSOR_DELAY_GAME; // ~50 Hz
        }
        return SensorManager.SENSOR_DELAY_UI; // ~16-20 Hz (eco)
    }

    private void stopTracking() {
        store.setTrackingEnabled(false);
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
        isTracking = false;
        releaseWakeLock();
        stopForeground(true);
        broadcastState(store.getTodaySteps(), false);
    }

    private void acquireWakeLock() {
        try {
            if (wakeLock == null) {
                PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
                if (pm != null) {
                    wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "StepBB::StepLock");
                    wakeLock.setReferenceCounted(false);
                }
            }
            if (wakeLock != null && !wakeLock.isHeld()) {
                wakeLock.acquire();
            }
        } catch (Exception ignored) {}
    }

    private void releaseWakeLock() {
        try {
            if (wakeLock != null && wakeLock.isHeld()) {
                wakeLock.release();
            }
        } catch (Exception ignored) {}
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event != null && event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            detector.onAccelerometerChanged(event.values[0], event.values[1], event.values[2], event.timestamp);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    public void onStep() {
        long now = System.currentTimeMillis();
        if (lastStepWallMs > 0L) {
            long delta = now - lastStepWallMs;
            if (delta > 0L && delta <= 4000L) {
                activeMsRemainder += delta;
                if (activeMsRemainder >= 1000L) {
                    int sec = (int) (activeMsRemainder / 1000L);
                    activeMsRemainder %= 1000L;
                    store.addTodayActiveSeconds(sec);
                }
            }
        }
        lastStepWallMs = now;

        int steps = store.incrementToday();
        broadcastState(steps, true);
        if (steps - lastNotifiedSteps >= 5 || steps < lastNotifiedSteps) {
            lastNotifiedSteps = steps;
            updateNotification(steps);
        }
    }

    private void broadcastState(int steps, boolean tracking) {
        Intent i = new Intent(ACTION_STEP_UPDATE);
        i.putExtra(EXTRA_STEPS, steps);
        i.putExtra(EXTRA_TRACKING, tracking);
        sendBroadcast(i);
    }

    private void updateNotification(int steps) {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            nm.notify(NOTIF_ID, buildNotification(steps));
        }
    }

    private Notification buildNotification(int steps) {
        Intent openIntent = new Intent(this, MainActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(this, 0, openIntent, PendingIntent.FLAG_UPDATE_CURRENT);

        String formatted = NumberFormat.getIntegerInstance(Locale.US).format(steps);
        int goal = store.getDailyGoal();
        String sub = NumberFormat.getIntegerInstance(Locale.US).format(goal) + " goal · " + store.getPowerMode();

        Notification.Builder builder = new Notification.Builder(this)
                .setSmallIcon(R.drawable.ic_launcher)
                .setContentTitle(formatted + " steps today")
                .setContentText(sub)
                .setContentIntent(pi)
                .setOngoing(true);

        if (Build.VERSION.SDK_INT >= 16) {
            return builder.build();
        }
        return builder.getNotification();
    }

    @Override
    public void onDestroy() {
        if (store != null) store.backupNow();
        if (sensorManager != null) sensorManager.unregisterListener(this);
        releaseWakeLock();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
