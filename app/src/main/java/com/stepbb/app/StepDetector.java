package com.stepbb.app;

public class StepDetector {

    public interface Listener {
        void onStep();
    }

    private final Listener listener;
    private float threshold = 1.65f; // m/s^2 linear acceleration delta
    private long minStepIntervalNs = 260_000_000L; // 260ms (~3.8 steps/sec max)
    private long lastStepTimeNs = 0L;

    private float gravity = 9.81f;
    private float lastFiltered = 0f;
    private boolean rising = false;
    private float peak = 0f;
    private float valley = 0f;

    public StepDetector(Listener listener) {
        this.listener = listener;
    }

    public void setSensitivity(String sensitivity) {
        if ("high".equals(sensitivity)) {
            threshold = 1.2f;
        } else if ("low".equals(sensitivity)) {
            threshold = 2.25f;
        } else {
            threshold = 1.65f;
        }
    }

    public void onAccelerometerChanged(float x, float y, float z, long timestampNs) {
        float mag = (float) Math.sqrt(x * x + y * y + z * z);

        // Low-pass filter to track gravity baseline slowly
        gravity = 0.90f * gravity + 0.10f * mag;
        // High-pass linear acceleration
        float linear = mag - gravity;
        // Light smoothing to suppress single-sample spikes
        float filtered = 0.65f * lastFiltered + 0.35f * linear;

        if (filtered > lastFiltered) {
            if (!rising) {
                rising = true;
                valley = lastFiltered;
            }
            if (filtered > peak) {
                peak = filtered;
            }
        } else if (filtered < lastFiltered) {
            if (rising) {
                rising = false;
                float amp = peak - valley;
                if (amp >= threshold && peak > 0.6f) {
                    if (timestampNs - lastStepTimeNs >= minStepIntervalNs) {
                        lastStepTimeNs = timestampNs;
                        if (listener != null) {
                            listener.onStep();
                        }
                    }
                }
                peak = 0f;
            }
            if (filtered < valley) {
                valley = filtered;
            }
        }

        lastFiltered = filtered;
    }
}
