package com.stepbb.app;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class TrendsActivity extends Activity {

    private StepStore store;
    private BarChartView barChart;
    private TextView btnModeHourly, btnMode30d;
    private TextView tvTrendsStreak, tvTrendsBest, tvTrends30d;
    private boolean showHourly = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trends);

        store = new StepStore(this);

        TextView btnBack = (TextView) findViewById(R.id.btnTrendsBack);
        TextView tvTitle = (TextView) findViewById(R.id.tvTrendsTitle);
        btnBack.setTypeface(FontHelper.bold(this));
        tvTitle.setTypeface(FontHelper.bold(this));
        btnBack.setBackground(pillDrawable(0xFFEFECE5, 0, 0, 99));
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        LinearLayout cardStreak = (LinearLayout) findViewById(R.id.cardStreak);
        LinearLayout cardBest = (LinearLayout) findViewById(R.id.cardBest);
        LinearLayout card30d = (LinearLayout) findViewById(R.id.card30d);
        LinearLayout cardChart = (LinearLayout) findViewById(R.id.cardChart);

        cardStreak.setBackground(pillDrawable(0xFFF4F2EC, 0xFFE7E5DF, 1, 10));
        cardBest.setBackground(pillDrawable(0xFFF4F2EC, 0xFFE7E5DF, 1, 10));
        card30d.setBackground(pillDrawable(0xFFF4F2EC, 0xFFE7E5DF, 1, 10));
        cardChart.setBackground(pillDrawable(0xFFF4F2EC, 0xFFE7E5DF, 1, 12));

        tvTrendsStreak = (TextView) findViewById(R.id.tvTrendsStreak);
        tvTrendsBest = (TextView) findViewById(R.id.tvTrendsBest);
        tvTrends30d = (TextView) findViewById(R.id.tvTrends30d);

        btnModeHourly = (TextView) findViewById(R.id.btnModeHourly);
        btnMode30d = (TextView) findViewById(R.id.btnMode30d);
        barChart = (BarChartView) findViewById(R.id.barChart);

        btnModeHourly.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showHourly = true;
                refresh();
            }
        });

        btnMode30d.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showHourly = false;
                refresh();
            }
        });

        tvTrendsStreak.setTypeface(FontHelper.black(this));
        tvTrendsBest.setTypeface(FontHelper.black(this));
        tvTrends30d.setTypeface(FontHelper.black(this));
        ((TextView) findViewById(R.id.tvTrendsStreakLbl)).setTypeface(FontHelper.semibold(this));
        ((TextView) findViewById(R.id.tvTrendsBestLbl)).setTypeface(FontHelper.semibold(this));
        ((TextView) findViewById(R.id.tvTrends30dLbl)).setTypeface(FontHelper.semibold(this));
        btnModeHourly.setTypeface(FontHelper.bold(this));
        btnMode30d.setTypeface(FontHelper.bold(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.US);

        int streak = store.getCurrentStreak();
        int best = store.getBestDaySteps();
        int total30 = store.get30DayTotal();

        tvTrendsStreak.setText(streak + "d");
        tvTrendsBest.setText(nf.format(best));
        if (total30 >= 1000) {
            tvTrends30d.setText(String.format(Locale.US, "%.1fk", total30 / 1000.0));
        } else {
            tvTrends30d.setText(nf.format(total30));
        }

        if (showHourly) {
            btnModeHourly.setBackground(pillDrawable(0xFF18181B, 0, 0, 99));
            btnModeHourly.setTextColor(0xFFFAF9F6);
            btnMode30d.setBackground(pillDrawable(0xFFEFECE5, 0xFFE7E5DF, 1, 99));
            btnMode30d.setTextColor(0xFF57534E);

            String todayKey = StepStore.todayKey();
            int[] hourly = new int[24];
            for (int h = 0; h < 24; h++) {
                hourly[h] = store.getHourlySteps(todayKey, h);
            }
            barChart.setData(hourly, new String[]{"00", "06", "12", "18", "23"});
        } else {
            btnMode30d.setBackground(pillDrawable(0xFF18181B, 0, 0, 99));
            btnMode30d.setTextColor(0xFFFAF9F6);
            btnModeHourly.setBackground(pillDrawable(0xFFEFECE5, 0xFFE7E5DF, 1, 99));
            btnModeHourly.setTextColor(0xFF57534E);

            int[] days = new int[30];
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, -29);
            for (int i = 0; i < 30; i++) {
                String key = fmt.format(cal.getTime());
                days[i] = store.getSteps(key);
                cal.add(Calendar.DAY_OF_YEAR, 1);
            }
            barChart.setData(days, new String[]{"-29d", "-15d", "Today"});
        }
    }

    private GradientDrawable pillDrawable(int fill, int stroke, int strokeDp, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        if (strokeDp > 0) {
            d.setStroke(dp(strokeDp), stroke);
        }
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    private int dp(int v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()));
    }
}
