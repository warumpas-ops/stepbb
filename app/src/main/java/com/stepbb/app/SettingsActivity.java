package com.stepbb.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class SettingsActivity extends Activity {

    private StepStore store;
    private ArcGoalView arcGoalView;
    private Button btnSensLow, btnSensNormal, btnSensHigh;
    private Button btnModeEco, btnModeBalanced;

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

        arcGoalView = (ArcGoalView) findViewById(R.id.arcGoalView);
        btnSensLow = (Button) findViewById(R.id.btnSensLow);
        btnSensNormal = (Button) findViewById(R.id.btnSensNormal);
        btnSensHigh = (Button) findViewById(R.id.btnSensHigh);
        btnModeEco = (Button) findViewById(R.id.btnModeEco);
        btnModeBalanced = (Button) findViewById(R.id.btnModeBalanced);

        btnBack.setTypeface(FontHelper.bold(this));
        tvSettingsTitle.setTypeface(FontHelper.bold(this));
        lblDailyGoal.setTypeface(FontHelper.bold(this));
        lblSensitivity.setTypeface(FontHelper.bold(this));
        lblPowerMode.setTypeface(FontHelper.bold(this));
        lblPowerDesc.setTypeface(FontHelper.regular(this));

        btnSensLow.setTypeface(FontHelper.bold(this));
        btnSensNormal.setTypeface(FontHelper.bold(this));
        btnSensHigh.setTypeface(FontHelper.bold(this));
        btnModeEco.setTypeface(FontHelper.bold(this));
        btnModeBalanced.setTypeface(FontHelper.bold(this));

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
