package com.clocky.app;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

/**
 * Watches the hinge angle sensor (Galaxy Z Fold and other foldables) to find out
 * whether the phone is half open, e.g. standing on a desk like a tiny laptop.
 */
public class FoldDetector implements SensorEventListener {

    /** Sensor.TYPE_HINGE_ANGLE, added in API 30. */
    private static final int TYPE_HINGE_ANGLE = 36;

    public interface Listener {
        void onFoldChanged(boolean halfOpen, float angle);
    }

    private final SensorManager sm;
    private final Sensor hinge;
    private final Listener listener;
    private boolean halfOpen;
    private float angle = -1f;

    public FoldDetector(Context ctx, Listener listener) {
        this.listener = listener;
        sm = (SensorManager) ctx.getSystemService(Context.SENSOR_SERVICE);
        hinge = sm != null ? sm.getDefaultSensor(TYPE_HINGE_ANGLE) : null;
    }

    public boolean available() {
        return hinge != null;
    }

    public boolean isHalfOpen() {
        return halfOpen;
    }

    public float angle() {
        return angle;
    }

    public void start() {
        if (hinge != null) sm.registerListener(this, hinge, SensorManager.SENSOR_DELAY_NORMAL);
    }

    public void stop() {
        if (hinge != null) sm.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent e) {
        angle = e.values[0];
        // hysteresis so the layout doesn't flap around the thresholds
        boolean now;
        if (halfOpen) now = angle > 15f && angle < 165f;
        else now = angle > 25f && angle < 155f;
        if (now != halfOpen) {
            halfOpen = now;
            listener.onFoldChanged(halfOpen, angle);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}
