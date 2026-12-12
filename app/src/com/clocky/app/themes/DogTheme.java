package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import com.clocky.app.ClockState;

/** The time printed on a big dog bone, with paw prints trotting across the floor. */
public class DogTheme extends ClockTheme {

    private static final int BROWN = 0xFF5B3A21;

    private final Paint bg = new Paint();
    private final Paint paw = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bone = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TimeLayout layout = new TimeLayout();

    public DogTheme() {
        Typeface t = font("sans-serif-black", Typeface.NORMAL);
        main.setTypeface(t);
        main.setFontFeatureSettings("tnum");
        small.setTypeface(t);
        date.setTypeface(font("sans-serif-medium", Typeface.NORMAL));
        date.setLetterSpacing(0.12f);
    }

    @Override public String id() { return "dog"; }
    @Override public String name() { return "Dog"; }
    @Override public boolean animated(ClockState s) { return true; }
    @Override protected int auxColor(ClockState s) { return 0xFFFFF4E0; }
    @Override protected Typeface auxTypeface() { return font("sans-serif-black", Typeface.NORMAL); }

    @Override
    public void drawBackground(Canvas c, RectF f, ClockState s) {
        bg.setShader(new RadialGradient(f.centerX(), f.centerY(), Math.max(f.width(), f.height()) * 0.75f,
                0xFF4A8FA8, 0xFF1E4A5E, Shader.TileMode.CLAMP));
        c.drawRect(f, bg);
        float m = Math.min(f.width(), f.height());
        float t = s.anim / 1000f;
        // a trail of paw prints that appears step by step and fades out
        int steps = 14;
        float stepTime = 0.6f;
        int cur = (int) (t / stepTime);
        float trailY = f.bottom - f.height() * 0.14f;
        for (int k = 0; k < steps; k++) {
            int stepNo = cur - k;
            if (stepNo < 0) continue;
            float progress = (stepNo % 30) / 30f;
            float x = f.left + f.width() * (-0.05f + 1.1f * progress);
            float y = trailY + ((stepNo % 2 == 0) ? -m * 0.035f : m * 0.035f)
                    + (float) Math.sin(stepNo * 0.4) * m * 0.03f;
            int alpha = (int) (110 * (1f - k / (float) steps));
            drawPaw(c, x, y, m * 0.03f, alpha, 90);
        }
        // scattered faint prints in the background
        for (int i = 0; i < 18; i++) {
            drawPaw(c, f.left + rand(i * 5) * f.width(), f.top + rand(i * 5 + 1) * f.height() * 0.75f,
                    m * 0.022f, 26, rand(i * 5 + 2) * 360f);
        }
    }

    private void drawPaw(Canvas c, float x, float y, float r, int alpha, float angle) {
        paw.setColor(withAlpha(0xFFFFFFFF, alpha));
        c.save();
        c.rotate(angle, x, y);
        c.drawOval(new RectF(x - r, y - r * 0.6f, x + r, y + r * 0.9f), paw);
        float[][] toes = {{-0.95f, -1.0f}, {-0.35f, -1.45f}, {0.35f, -1.45f}, {0.95f, -1.0f}};
        for (float[] o : toes) c.drawCircle(x + o[0] * r, y + o[1] * r, r * 0.34f, paw);
        c.restore();
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        float m = Math.min(r.width(), r.height());
        RectF area = new RectF(r.left, r.top, r.right, r.bottom - (s.split ? 0 : r.height() * 0.1f));
        // bone shape: a rounded bar with two knobs on each end
        float bw = Math.min(area.width() * 0.8f, m * 1.7f), bh = Math.min(area.height() * 0.42f, m * 0.4f);
        float cx = area.centerX(), cy = area.centerY();
        float knob = bh * 0.38f;
        Path b = new Path();
        b.addRoundRect(new RectF(cx - bw / 2f + knob, cy - bh * 0.34f, cx + bw / 2f - knob, cy + bh * 0.34f),
                bh * 0.1f, bh * 0.1f, Path.Direction.CW);
        float[] xs = {cx - bw / 2f + knob, cx + bw / 2f - knob};
        for (float kx : xs) {
            b.addCircle(kx, cy - bh * 0.27f, knob, Path.Direction.CW);
            b.addCircle(kx, cy + bh * 0.27f, knob, Path.Direction.CW);
        }
        bone.setColor(0xFFFFF7EA);
        bone.setShadowLayer(m * 0.03f, 0, m * 0.015f, 0x66000000);
        c.drawPath(b, bone);
        bone.clearShadowLayer();

        RectF inner = new RectF(cx - bw / 2f + knob * 1.15f, cy - bh * 0.34f, cx + bw / 2f - knob * 1.15f, cy + bh * 0.34f);
        layout.measure(inner, s, main, small, date, s.hhmm(), s.showSeconds ? s.ss() : null,
                s.use24h ? null : s.ampm(), null, 0.95f);
        main.setColor(BROWN);
        small.setColor(0xFFC0602A);
        layout.draw(c, main, small, date);

        if (s.dateInClock) {
            String d = s.dateText.toUpperCase();
            fitText(date, d, area.width() * 0.8f, m * 0.035f);
            date.setColor(0xFFFFF4E0);
            date.setTextAlign(Paint.Align.CENTER);
            date.setShadowLayer(m * 0.01f, 0, 0, 0x88000000);
            c.drawText(d, cx, cy + bh * 0.5f + knob * 0.4f + date.getTextSize(), date);
        }
    }
}
