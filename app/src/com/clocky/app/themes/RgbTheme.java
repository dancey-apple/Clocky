package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Typeface;

import com.clocky.app.ClockState;

/** Gaming-rig RGB: a rainbow wave scrolling through the digits, the frame and an LED strip. */
public class RgbTheme extends ClockTheme {

    private static final int[] RAINBOW = {
            0xFFFF0040, 0xFFFF8000, 0xFFFFFF00, 0xFF00FF40, 0xFF00FFFF, 0xFF0060FF, 0xFFB000FF, 0xFFFF0040};

    private final Paint frame = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint led = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint grid = new Paint();
    private final Matrix shift = new Matrix();
    private final TimeLayout layout = new TimeLayout();

    public RgbTheme() {
        Typeface t = font("sans-serif-condensed", Typeface.BOLD);
        main.setTypeface(t);
        main.setFontFeatureSettings("tnum");
        small.setTypeface(t);
        date.setTypeface(font("monospace", Typeface.BOLD));
        date.setLetterSpacing(0.15f);
        frame.setStyle(Paint.Style.STROKE);
    }

    @Override public String id() { return "rgb"; }
    @Override public String name() { return "RGB"; }
    @Override public boolean animated(ClockState s) { return true; }

    private float hue(ClockState s) {
        return (s.anim / 1000f * 72f) % 360f; // full loop every 5 s
    }

    @Override protected int auxColor(ClockState s) { return hsv(hue(s), 0.6f, 1f); }
    @Override protected Typeface auxTypeface() { return font("sans-serif-condensed", Typeface.BOLD); }

    @Override
    public void drawBackground(Canvas c, RectF f, ClockState s) {
        c.drawColor(0xFF050508);
        float m = Math.min(f.width(), f.height());
        float step = m / 22f;
        grid.setColor(0xFF101018);
        grid.setStrokeWidth(1f);
        for (float x = f.left; x < f.right; x += step) c.drawLine(x, f.top, x, f.bottom, grid);
        for (float y = f.top; y < f.bottom; y += step) c.drawLine(f.left, y, f.right, y, grid);

        float ph = s.anim / 1000f * 0.2f;
        // rainbow frame flowing around the edge
        float inset = m * 0.025f;
        RectF fr = new RectF(f.left + inset, f.top + inset, f.right - inset, f.bottom - inset);
        SweepGradient sweep = new SweepGradient(f.centerX(), f.centerY(), RAINBOW, null);
        shift.setRotate(ph * 360f, f.centerX(), f.centerY());
        sweep.setLocalMatrix(shift);
        frame.setShader(sweep);
        frame.setStrokeWidth(m * 0.012f);
        frame.setShadowLayer(m * 0.02f, 0, 0, hsv(hue(s), 1, 1));
        c.drawRoundRect(fr, m * 0.04f, m * 0.04f, frame);
        frame.clearShadowLayer();

        // LED strip along the bottom
        int n = 32;
        float y = f.bottom - inset * 3.2f;
        float r = Math.min(f.width() / n * 0.25f, m * 0.012f);
        for (int i = 0; i < n; i++) {
            float x = f.left + inset * 3 + (f.width() - inset * 6) * (i + 0.5f) / n;
            int col = hsv(hue(s) - i * 360f / n, 1f, 1f);
            led.setColor(col);
            led.setShadowLayer(r * 2.5f, 0, 0, col);
            c.drawCircle(x, y, r, led);
        }
        led.clearShadowLayer();
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        layoutStandard(layout, r, s, main, small, date, 0.58f);
        if (layout.date != null) layout.date = layout.date.toUpperCase();
        float w = layout.timeW;
        LinearGradient wave = new LinearGradient(0, 0, w * 1.4f, 0, RAINBOW, null, Shader.TileMode.REPEAT);
        shift.setTranslate(layout.left + (s.anim / 1000f) * w * 0.28f, 0);
        wave.setLocalMatrix(shift);
        main.setShader(wave);
        main.setShadowLayer(layout.timeCap * 0.12f, 0, 0, hsv(hue(s), 1f, 1f));
        small.setShader(wave);
        date.setShader(wave);
        layout.draw(c, main, small, date);
    }
}
