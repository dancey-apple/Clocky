package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import com.clocky.app.ClockState;

/** Bold digits whose colours slowly cycle through the whole rainbow. */
public class ColorShiftTheme extends ClockTheme {

    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bg = new Paint();
    private final TimeLayout layout = new TimeLayout();

    public ColorShiftTheme() {
        main.setTypeface(font("sans-serif-black", Typeface.NORMAL));
        main.setFontFeatureSettings("tnum");
        small.setTypeface(font("sans-serif-black", Typeface.NORMAL));
        small.setFontFeatureSettings("tnum");
        date.setTypeface(font("sans-serif-medium", Typeface.NORMAL));
        date.setLetterSpacing(0.15f);
    }

    @Override public String id() { return "colorshift"; }
    @Override public String name() { return "Color Shift"; }
    @Override public boolean animated(ClockState s) { return true; }

    private float hue(ClockState s) {
        return (s.anim / 1000f * 6f) % 360f; // full cycle every minute
    }

    @Override
    protected int auxColor(ClockState s) {
        return hsv(hue(s) + 60, 0.6f, 1f);
    }

    @Override
    public void drawBackground(Canvas c, RectF full, ClockState s) {
        c.drawColor(0xFF000000);
        float h = hue(s);
        float t = s.anim / 1000f;
        float cx = full.centerX() + (float) Math.sin(t * 0.13) * full.width() * 0.2f;
        float cy = full.centerY() + (float) Math.cos(t * 0.11) * full.height() * 0.2f;
        bg.setShader(new RadialGradient(cx, cy, Math.max(full.width(), full.height()) * 0.7f,
                withAlpha(hsv(h + 180, 0.9f, 0.6f), 90), 0x00000000, Shader.TileMode.CLAMP));
        c.drawRect(full, bg);
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        layoutStandard(layout, r, s, main, small, date, 0.62f);
        float h = hue(s);
        int c1 = hsv(h, 0.85f, 1f), c2 = hsv(h + 60, 0.85f, 1f), c3 = hsv(h + 120, 0.85f, 1f);
        float x0 = layout.left, x1 = layout.left + layout.timeW;
        main.setShader(new LinearGradient(x0, 0, x1, 0, new int[]{c1, c2, c3}, null,
                Shader.TileMode.CLAMP));
        main.setShadowLayer(layout.timeCap * 0.08f, 0, 0, withAlpha(c2, 160));
        small.setColor(c3);
        small.setShadowLayer(layout.timeCap * 0.05f, 0, 0, withAlpha(c3, 160));
        date.setColor(hsv(h + 60, 0.4f, 1f));
        layout.draw(c, main, small, date);
    }
}
