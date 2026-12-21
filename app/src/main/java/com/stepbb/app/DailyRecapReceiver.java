package com.stepbb.app;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import java.text.NumberFormat;
import java.util.Locale;

public class DailyRecapReceiver extends BroadcastReceiver {

    private static final int RECAP_NOTIF_ID = 4202;

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent != null ? intent.getAction() : null;
        StepStore store = new StepStore(context);

        if (Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            DailyRecapScheduler.schedule(context);
            DailyRecapScheduler.scheduleMidnightReset(context);
            if (store.isTrackingEnabled()) {
                Intent s = new Intent(context, StepService.class);
                s.setAction(StepService.ACTION_START);
                context.startService(s);
            }
            return;
        }

        if (DailyRecapScheduler.ACTION_MIDNIGHT_RESET.equals(action)) {
            store.backupNow();
            if (store.isTrackingEnabled()) {
                Intent s = new Intent(context, StepService.class);
                s.setAction(StepService.ACTION_MIDNIGHT_REFRESH);
                context.startService(s);
            }
            DailyRecapScheduler.scheduleMidnightReset(context);
            return;
        }

        if (!store.isRecapEnabled()) {
            return;
        }

        int steps = store.getTodaySteps();
        int goal = store.getDailyGoal();
        int pct = Math.round((steps * 100f) / Math.max(1, goal));
        double km = (steps * store.getStrideMeters()) / 1000.0;
        int kcal = Math.round(steps * store.getKcalPerStep());

        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.US);
        String title = (steps >= goal)
                ? ("Goal Reached! " + nf.format(steps) + " steps")
                : ("Today's Recap · " + nf.format(steps) + " steps");
        String body = String.format(Locale.US, "%.1f km · %d kcal · %d%% of %s goal",
                km, kcal, pct, nf.format(goal));

        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(context, 1, openIntent, PendingIntent.FLAG_UPDATE_CURRENT);

        Notification.Builder builder = new Notification.Builder(context)
                .setSmallIcon(R.drawable.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setContentIntent(pi)
                .setAutoCancel(true)
                .setDefaults(Notification.DEFAULT_ALL);

        Notification notif = (Build.VERSION.SDK_INT >= 16)
                ? builder.build()
                : builder.getNotification();

        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            nm.notify(RECAP_NOTIF_ID, notif);
        }

        // Schedule tomorrow's recap
        DailyRecapScheduler.schedule(context);
    }
}
