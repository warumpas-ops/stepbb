package com.stepbb.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import java.util.Calendar;

public class DailyRecapScheduler {

    public static final String ACTION_RECAP = "com.stepbb.app.DAILY_RECAP";
    public static final String ACTION_MIDNIGHT_RESET = "com.stepbb.app.MIDNIGHT_RESET";
    private static final int REQUEST_CODE_RECAP = 9102;
    private static final int REQUEST_CODE_MIDNIGHT = 9103;

    public static void schedule(Context ctx) {
        if (ctx == null) return;
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        Intent intent = new Intent(ctx, DailyRecapReceiver.class);
        intent.setAction(ACTION_RECAP);
        PendingIntent pi = PendingIntent.getBroadcast(ctx, REQUEST_CODE_RECAP, intent, PendingIntent.FLAG_UPDATE_CURRENT);
        am.cancel(pi);

        StepStore store = new StepStore(ctx);
        if (!store.isRecapEnabled()) {
            return;
        }

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, store.getRecapHour());
        cal.set(Calendar.MINUTE, store.getRecapMinute());
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        if (cal.getTimeInMillis() <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }

        am.set(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
    }

    public static void scheduleMidnightReset(Context ctx) {
        if (ctx == null) return;
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        Intent intent = new Intent(ctx, DailyRecapReceiver.class);
        intent.setAction(ACTION_MIDNIGHT_RESET);
        PendingIntent pi = PendingIntent.getBroadcast(ctx, REQUEST_CODE_MIDNIGHT, intent, PendingIntent.FLAG_UPDATE_CURRENT);
        am.cancel(pi);

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 2);
        cal.set(Calendar.MILLISECOND, 0);

        am.set(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
    }
}
