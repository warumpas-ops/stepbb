package com.stepbb.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import java.text.NumberFormat;
import java.util.Locale;

public class ArcGoalView extends View {

    public interface OnGoalChangeListener {
        void onGoalChanged(int goal);
    }

    private static final int MIN_GOAL = 1000;
    private static final int MAX_GOAL = 25000;
    private static final int STEP = 500;
    private static final float START_ANGLE = 135f;
    private static final float SWEEP_ANGLE = 270f;

    private int goal = 8000;
    private double strideMeters = 0.72625;
    private float kcalPerStep = 0.0371f;
    private OnGoalChangeListener listener;

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint progPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbDotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint numPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arcRect = new RectF();

    private float cx, cy, radius;

    public ArcGoalView(Context context) {
        super(context);
        init(context);
    }

    public ArcGoalView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public ArcGoalView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context ctx) {
        float strokePx = dp(12);

        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(strokePx);
        trackPaint.setStrokeCap(Paint.Cap.ROUND);
        trackPaint.setColor(Color.parseColor("#E7E5DF"));

        progPaint.setStyle(Paint.Style.STROKE);
        progPaint.setStrokeWidth(strokePx);
        progPaint.setStrokeCap(Paint.Cap.ROUND);
        progPaint.setColor(Color.parseColor("#2563EB"));

        thumbBorderPaint.setStyle(Paint.Style.FILL);
        thumbBorderPaint.setColor(Color.parseColor("#FAF9F6"));

        thumbFillPaint.setStyle(Paint.Style.FILL);
        thumbFillPaint.setColor(Color.parseColor("#18181B"));

        thumbDotPaint.setStyle(Paint.Style.FILL);
        thumbDotPaint.setColor(Color.parseColor("#2563EB"));

        numPaint.setTypeface(FontHelper.black(ctx));
        numPaint.setColor(Color.parseColor("#18181B"));
        numPaint.setTextSize(sp(34));
        numPaint.setTextAlign(Paint.Align.CENTER);

        subPaint.setTypeface(FontHelper.semibold(ctx));
        subPaint.setColor(Color.parseColor("#8A867D"));
        subPaint.setTextSize(sp(12));
        subPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setGoal(int goal) {
        this.goal = snap(goal);
        invalidate();
    }

    public int getGoal() {
        return goal;
    }

    public void setCalibration(double strideMeters, float kcalPerStep) {
        this.strideMeters = strideMeters;
        this.kcalPerStep = kcalPerStep;
        invalidate();
    }

    public void setOnGoalChangeListener(OnGoalChangeListener listener) {
        this.listener = listener;
    }

    private int snap(int val) {
        int snapped = Math.round(val / (float) STEP) * STEP;
        if (snapped < MIN_GOAL) return MIN_GOAL;
        if (snapped > MAX_GOAL) return MAX_GOAL;
        return snapped;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float pad = dp(18);
        float availW = w - pad * 2f;
        float availH = h - pad * 2f;
        float diameter = Math.min(availW, availH);
        radius = diameter / 2f;
        cx = w / 2f;
        cy = h / 2f + dp(4);
        arcRect.set(cx - radius, cy - radius, cx + radius, cy + radius);

        float strokePx = Math.max(dp(8), radius * 0.17f);
        trackPaint.setStrokeWidth(strokePx);
        progPaint.setStrokeWidth(strokePx);
        numPaint.setTextSize(Math.max(sp(18), radius * 0.42f));
        subPaint.setTextSize(Math.max(sp(9.5f), radius * 0.17f));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (radius <= 0) return;

        float t = (goal - MIN_GOAL) / (float) (MAX_GOAL - MIN_GOAL);
        float sweep = t * SWEEP_ANGLE;

        // Background open arc & active progress arc
        canvas.drawArc(arcRect, START_ANGLE, SWEEP_ANGLE, false, trackPaint);
        if (sweep > 0.5f) {
            canvas.drawArc(arcRect, START_ANGLE, sweep, false, progPaint);
        }

        // Center goal number & distance/kcal preview
        String numStr = NumberFormat.getIntegerInstance(Locale.US).format(goal);
        double km = (goal * strideMeters) / 1000.0;
        int kcal = Math.round(goal * kcalPerStep);
        String subStr = String.format(Locale.US, "%.1f km · ~%d kcal", km, kcal);

        canvas.drawText(numStr, cx, cy + radius * 0.10f, numPaint);
        canvas.drawText(subStr, cx, cy + radius * 0.36f, subPaint);

        // Draggable circle handle
        double rad = Math.toRadians(START_ANGLE + sweep);
        float tx = (float) (cx + radius * Math.cos(rad));
        float ty = (float) (cy + radius * Math.sin(rad));

        float thumbR = Math.max(dp(9), radius * 0.16f);
        canvas.drawCircle(tx, ty, thumbR + dp(2.5f), thumbBorderPaint);
        canvas.drawCircle(tx, ty, thumbR, thumbFillPaint);
        canvas.drawCircle(tx, ty, thumbR * 0.33f, thumbDotPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
            if (getParent() != null) {
                getParent().requestDisallowInterceptTouchEvent(true);
            }
            updateFromTouch(event.getX(), event.getY());
            return true;
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            if (getParent() != null) {
                getParent().requestDisallowInterceptTouchEvent(false);
            }
            return true;
        }
        return super.onTouchEvent(event);
    }

    private void updateFromTouch(float x, float y) {
        double deg = Math.toDegrees(Math.atan2(y - cy, x - cx));
        if (deg < 0) deg += 360.0;

        double span;
        if (deg >= 135.0) {
            span = deg - 135.0;
        } else if (deg <= 45.0) {
            span = deg + 225.0;
        } else {
            // Bottom gap (45° to 135°): snap to nearest end
            span = (deg < 90.0) ? SWEEP_ANGLE : 0.0;
        }

        float t = Math.max(0f, Math.min(1f, (float) (span / SWEEP_ANGLE)));
        int next = snap(Math.round(MIN_GOAL + t * (MAX_GOAL - MIN_GOAL)));
        if (next != goal) {
            goal = next;
            invalidate();
            if (listener != null) {
                listener.onGoalChanged(goal);
            }
        }
    }

    private float dp(float dp) {
        return dp * getResources().getDisplayMetrics().density;
    }

    private float sp(float sp) {
        return sp * getResources().getDisplayMetrics().scaledDensity;
    }
}
