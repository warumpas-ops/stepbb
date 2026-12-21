package com.stepbb.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import java.util.Calendar;

public class DailyRecapScheduler {

    private static final String ACTION_RECAP = "com.stepbb.app.DAILY_RECAP";
    private static final int REQUEST_CODE = 9102;

    public static void schedule(Context ctx) {
        if (ctx == null) return;
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        Intent intent = new Intent(ctx, DailyRecapReceiver.class);
        intent.setAction(ACTION_RECAP);
        PendingIntent pi = PendingIntent.getBroadcast(ctx, REQUEST_CODE, intent, PendingIntent.FLAG_UPDATE_CURRENT);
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
}
