package com.stepbb.app;

import android.app.Activity;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.TimePicker;
import java.util.Locale;

public class SettingsActivity extends Activity {

    private StepStore store;
    private ArcGoalView arcGoalView;
    private Button btnSensLow, btnSensNormal, btnSensHigh;
    private Button btnModeEco, btnModeBalanced;
    private Button btnRecapOff, btnRecapOn, btnRecapTime;
    private TextView tvBackupStatus;
    private TextView btnBackupNow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        store = new StepStore(this);
        TextView btnBack = (TextView) findViewById(R.id.btnBack);
        TextView tvSettingsTitle = (TextView) findViewById(R.id.tvSettingsTitle);
        TextView lblDailyGoal = (TextView) findViewById(R.id.lblDailyGoal);
        TextView lblSensitivity = (TextView) findViewById(R.id.lblSensitivity);
        TextView lblPowerMode = (TextView) findViewById(R.id.lblPowerMode);
        TextView lblPowerDesc = (TextView) findViewById(R.id.lblPowerDesc);
        TextView lblRecap = (TextView) findViewById(R.id.lblRecap);
        TextView lblRecapDesc = (TextView) findViewById(R.id.lblRecapDesc);
        TextView lblBackup = (TextView) findViewById(R.id.lblBackup);
        LinearLayout backupBar = (LinearLayout) findViewById(R.id.backupBar);

        arcGoalView = (ArcGoalView) findViewById(R.id.arcGoalView);
        btnSensLow = (Button) findViewById(R.id.btnSensLow);
        btnSensNormal = (Button) findViewById(R.id.btnSensNormal);
        btnSensHigh = (Button) findViewById(R.id.btnSensHigh);
        btnModeEco = (Button) findViewById(R.id.btnModeEco);
        btnModeBalanced = (Button) findViewById(R.id.btnModeBalanced);
        btnRecapOff = (Button) findViewById(R.id.btnRecapOff);
        btnRecapOn = (Button) findViewById(R.id.btnRecapOn);
        btnRecapTime = (Button) findViewById(R.id.btnRecapTime);
        tvBackupStatus = (TextView) findViewById(R.id.tvBackupStatus);
        btnBackupNow = (TextView) findViewById(R.id.btnBackupNow);

        btnBack.setTypeface(FontHelper.bold(this));
        tvSettingsTitle.setTypeface(FontHelper.bold(this));
        lblDailyGoal.setTypeface(FontHelper.bold(this));
        lblSensitivity.setTypeface(FontHelper.bold(this));
        lblPowerMode.setTypeface(FontHelper.bold(this));
        lblPowerDesc.setTypeface(FontHelper.regular(this));
        lblRecap.setTypeface(FontHelper.bold(this));
        lblRecapDesc.setTypeface(FontHelper.regular(this));
        lblBackup.setTypeface(FontHelper.bold(this));
        tvBackupStatus.setTypeface(FontHelper.semibold(this));
        btnBackupNow.setTypeface(FontHelper.bold(this));

        btnSensLow.setTypeface(FontHelper.bold(this));
        btnSensNormal.setTypeface(FontHelper.bold(this));
        btnSensHigh.setTypeface(FontHelper.bold(this));
        btnModeEco.setTypeface(FontHelper.bold(this));
        btnModeBalanced.setTypeface(FontHelper.bold(this));
        btnRecapOff.setTypeface(FontHelper.bold(this));
        btnRecapOn.setTypeface(FontHelper.bold(this));
        btnRecapTime.setTypeface(FontHelper.bold(this));

        GradientDrawable barBg = new GradientDrawable();
        barBg.setColor(Color.parseColor("#EFECE5"));
        barBg.setCornerRadius(Math.round(12 * getResources().getDisplayMetrics().density));
        backupBar.setBackgroundDrawable(barBg);

        arcGoalView.setGoal(store.getDailyGoal());
        arcGoalView.setOnGoalChangeListener(new ArcGoalView.OnGoalChangeListener() {
            @Override
            public void onGoalChanged(int goal) {
                store.setDailyGoal(goal);
                refreshService();
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        View.OnClickListener sensClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String s = "normal";
                if (v == btnSensLow) s = "low";
                else if (v == btnSensHigh) s = "high";
                store.setSensitivity(s);
                refreshService();
                render();
            }
        };
        btnSensLow.setOnClickListener(sensClick);
        btnSensNormal.setOnClickListener(sensClick);
        btnSensHigh.setOnClickListener(sensClick);

        View.OnClickListener modeClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String m = (v == btnModeBalanced) ? "balanced" : "eco";
                store.setPowerMode(m);
                refreshService();
                render();
            }
        };
        btnModeEco.setOnClickListener(modeClick);
        btnModeBalanced.setOnClickListener(modeClick);

        btnRecapOff.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                store.setRecapEnabled(false);
                DailyRecapScheduler.schedule(SettingsActivity.this);
                render();
            }
        });
        btnRecapOn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                store.setRecapEnabled(true);
                DailyRecapScheduler.schedule(SettingsActivity.this);
                render();
            }
        });
        btnRecapTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new TimePickerDialog(SettingsActivity.this, new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                        store.setRecapEnabled(true);
                        store.setRecapTime(hourOfDay, minute);
                        DailyRecapScheduler.schedule(SettingsActivity.this);
                        render();
                    }
                }, store.getRecapHour(), store.getRecapMinute(), true).show();
            }
        });
        btnBackupNow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                store.backupNow();
                tvBackupStatus.setText("Saved · just now ✓");
            }
        });

        render();
    }

    private void refreshService() {
        if (store.isTrackingEnabled()) {
            Intent i = new Intent(this, StepService.class);
            i.setAction(StepService.ACTION_REFRESH_SETTINGS);
            startService(i);
        }
    }

    private void render() {
        String s = store.getSensitivity();
        stylePill(btnSensLow, "low".equals(s));
        stylePill(btnSensNormal, "normal".equals(s));
        stylePill(btnSensHigh, "high".equals(s));

        String m = store.getPowerMode();
        stylePill(btnModeEco, !"balanced".equals(m));
        stylePill(btnModeBalanced, "balanced".equals(m));

        boolean recapOn = store.isRecapEnabled();
        stylePill(btnRecapOn, recapOn);
        stylePill(btnRecapOff, !recapOn);
        btnRecapTime.setBackgroundDrawable(makePill(Color.parseColor("#EFECE5"), Color.parseColor("#E7E5DF")));
        btnRecapTime.setTextColor(recapOn ? Color.parseColor("#18181B") : Color.parseColor("#8A867D"));
        btnRecapTime.setText(String.format(Locale.US, "%02d:%02d", store.getRecapHour(), store.getRecapMinute()));

        tvBackupStatus.setText(store.getLastBackupLabel());
    }

    private void stylePill(Button btn, boolean active) {
        if (active) {
            btn.setBackgroundDrawable(makePill(Color.parseColor("#18181B"), Color.parseColor("#18181B")));
            btn.setTextColor(Color.parseColor("#FAF9F6"));
        } else {
            btn.setBackgroundDrawable(makePill(Color.parseColor("#EFECE5"), Color.parseColor("#E7E5DF")));
            btn.setTextColor(Color.parseColor("#57534E"));
        }
    }

    private GradientDrawable makePill(int fill, int stroke) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fill);
        gd.setStroke(1, stroke);
        gd.setCornerRadius(Math.round(19 * getResources().getDisplayMetrics().density));
        return gd;
    }
}
