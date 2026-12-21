package com.stepbb.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

public class BarChartView extends View {

    private int[] values = new int[0];
    private String[] axisLabels = new String[0];

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mutedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF barRect = new RectF();

    public BarChartView(Context context) {
        super(context);
        init(context);
    }

    public BarChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public BarChartView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        barPaint.setColor(0xD92563EB); // Cobalt #2563EB @ ~85%
        barPaint.setStyle(Paint.Style.FILL);

        mutedPaint.setColor(0x80D6D3CB); // Muted #D6D3CB @ 50%
        mutedPaint.setStyle(Paint.Style.FILL);

        linePaint.setColor(0xFFE7E5DF);
        linePaint.setStrokeWidth(dp(1));

        labelPaint.setColor(0xFF8A867D);
        labelPaint.setTextSize(dp(10));
        labelPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
    }

    public void setData(int[] values, String[] axisLabels) {
        this.values = values != null ? values : new int[0];
        this.axisLabels = axisLabels != null ? axisLabels : new String[0];
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        float axisH = dp(18);
        float topPad = dp(6);
        float chartBottom = h - axisH;
        float chartH = Math.max(dp(20), chartBottom - topPad);

        // Baseline divider above axis labels
        canvas.drawLine(0, chartBottom, w, chartBottom, linePaint);

        if (values.length > 0) {
            int max = 1;
            for (int v : values) {
                if (v > max) max = v;
            }

            float gap = dp(values.length > 25 ? 2.5f : 3f);
            float totalGaps = gap * Math.max(0, values.length - 1);
            float barW = Math.max(dp(2), (w - totalGaps) / values.length);
            float minBarH = dp(3);
            float r = dp(2);
            float barBottom = chartBottom - dp(4);
            float availH = Math.max(dp(10), barBottom - topPad);

            for (int i = 0; i < values.length; i++) {
                float left = i * (barW + gap);
                float right = left + barW;
                int v = values[i];
                if (v <= 0) {
                    barRect.set(left, barBottom - minBarH, right, barBottom);
                    canvas.drawRoundRect(barRect, r, r, mutedPaint);
                } else {
                    float bh = Math.max(minBarH, (v / (float) max) * availH);
                    barRect.set(left, barBottom - bh, right, barBottom);
                    canvas.drawRoundRect(barRect, r, r, barPaint);
                }
            }
        }

        if (axisLabels.length > 0) {
            float y = h - dp(3);
            if (axisLabels.length == 1) {
                labelPaint.setTextAlign(Paint.Align.CENTER);
                canvas.drawText(axisLabels[0], w / 2f, y, labelPaint);
            } else {
                for (int i = 0; i < axisLabels.length; i++) {
                    float frac = i / (float) (axisLabels.length - 1);
                    if (i == 0) {
                        labelPaint.setTextAlign(Paint.Align.LEFT);
                        canvas.drawText(axisLabels[i], 0, y, labelPaint);
                    } else if (i == axisLabels.length - 1) {
                        labelPaint.setTextAlign(Paint.Align.RIGHT);
                        canvas.drawText(axisLabels[i], w, y, labelPaint);
                    } else {
                        labelPaint.setTextAlign(Paint.Align.CENTER);
                        canvas.drawText(axisLabels[i], w * frac, y, labelPaint);
                    }
                }
            }
        }
    }

    private float dp(float v) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }
}
