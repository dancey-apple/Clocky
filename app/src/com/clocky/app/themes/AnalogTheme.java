package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Typeface;

import com.clocky.app.ClockState;

/**
 * Analog faces. {@code neon == false} is a cream station-style clock,
 * {@code neon == true} is a dark minimal face in the user's colour.
 */
public class AnalogTheme extends ClockTheme {

    private final boolean neon;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bg = new Paint();

    public AnalogTheme(boolean neon) {
        this.neon = neon;
        text.setTextAlign(Paint.Align.CENTER);
    }

    @Override public String id() { return neon ? "analogneon" : "analog"; }
    @Override public String name() { return neon ? "Analog Neon" : "Analog Classic"; }
    @Override public boolean supportsColor() { return neon; }
    @Override public int defaultColorIndex() { return 5; }

    @Override
    public boolean animated(ClockState s) {
        return s.showSeconds; // smooth sweeping second hand
    }

    @Override
    protected int auxColor(ClockState s) {
        return neon ? s.color : 0xFFF4EFE6;
    }

    @Override
    protected Typeface auxTypeface() {
        return neon ? super.auxTypeface() : font("serif", Typeface.NORMAL);
    }

    @Override
    public void drawBackground(Canvas c, RectF full, ClockState s) {
        if (neon) {
            c.drawColor(0xFF000000);
        } else {
            bg.setShader(new RadialGradient(full.centerX(), full.centerY(),
                    Math.max(full.width(), full.height()) * 0.7f, 0xFF2A2A30, 0xFF0B0B0E,
                    Shader.TileMode.CLAMP));
            c.drawRect(full, bg);
        }
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        float R = Math.min(r.width(), r.height()) * 0.44f;
        float cx = r.centerX(), cy = r.centerY();
        if (neon) drawNeonFace(c, cx, cy, R, s);
        else drawClassicFace(c, cx, cy, R, s);

        float sec = s.showSeconds ? s.secondsF() : s.second;
        float minute = s.minute + sec / 60f;
        float hour = (s.hour24 % 12) + minute / 60f;
        float aH = hour * 30f, aM = minute * 6f, aS = (s.showSeconds ? sec : 0) * 6f;

        if (neon) {
            int col = s.color;
            hand(c, cx, cy, aH, R * 0.5f, R * 0.04f, 0xFFFFFFFF, R * 0.03f, col, R * 0.06f);
            hand(c, cx, cy, aM, R * 0.78f, R * 0.028f, 0xFFFFFFFF, R * 0.03f, col, R * 0.06f);
            if (s.showSeconds) hand(c, cx, cy, aS, R * 0.88f, R * 0.01f, col, R * 0.04f, col, R * 0.18f);
            p.setStyle(Paint.Style.FILL);
            p.setColor(col);
            p.setShadowLayer(R * 0.04f, 0, 0, col);
            c.drawCircle(cx, cy, R * 0.035f, p);
            p.setColor(0xFF000000);
            p.clearShadowLayer();
            c.drawCircle(cx, cy, R * 0.015f, p);
        } else {
            int sh = 0x66000000;
            hand(c, cx, cy, aH, R * 0.52f, R * 0.055f, 0xFF1A1A1A, R * 0.02f, sh, R * 0.1f);
            hand(c, cx, cy, aM, R * 0.8f, R * 0.04f, 0xFF1A1A1A, R * 0.02f, sh, R * 0.12f);
            if (s.showSeconds) {
                hand(c, cx, cy, aS, R * 0.82f, R * 0.012f, 0xFFD32F2F, R * 0.02f, sh, R * 0.22f);
                // station style red disc near the tip
                double a = Math.toRadians(aS - 90);
                p.setStyle(Paint.Style.FILL);
                p.setColor(0xFFD32F2F);
                p.setShadowLayer(R * 0.02f, R * 0.01f, R * 0.015f, sh);
                c.drawCircle(cx + (float) Math.cos(a) * R * 0.66f, cy + (float) Math.sin(a) * R * 0.66f,
                        R * 0.045f, p);
            }
            p.setColor(0xFF1A1A1A);
            p.setShadowLayer(R * 0.02f, 0, 0, sh);
            c.drawCircle(cx, cy, R * 0.04f, p);
            p.clearShadowLayer();
            p.setColor(s.showSeconds ? 0xFFD32F2F : 0xFF555555);
            c.drawCircle(cx, cy, R * 0.018f, p);
        }
    }

    private void hand(Canvas c, float cx, float cy, float deg, float len, float width, int color,
                      float shadowR, int shadowColor, float tail) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(width);
        p.setColor(color);
        p.setShadowLayer(shadowR, neon ? 0 : shadowR * 0.5f, neon ? 0 : shadowR * 0.8f, shadowColor);
        double a = Math.toRadians(deg - 90);
        float dx = (float) Math.cos(a), dy = (float) Math.sin(a);
        c.drawLine(cx - dx * tail, cy - dy * tail, cx + dx * len, cy + dy * len, p);
        p.clearShadowLayer();
    }

    private void drawClassicFace(Canvas c, float cx, float cy, float R, ClockState s) {
        // metal bezel
        p.setStyle(Paint.Style.FILL);
        p.setShader(new SweepGradient(cx, cy,
                new int[]{0xFF8A8A8A, 0xFFEDEDED, 0xFF6E6E6E, 0xFFDADADA, 0xFF8A8A8A}, null));
        p.setShadowLayer(R * 0.06f, 0, R * 0.03f, 0xAA000000);
        c.drawCircle(cx, cy, R * 1.07f, p);
        p.clearShadowLayer();
        p.setShader(new RadialGradient(cx, cy - R * 0.3f, R * 1.3f, 0xFFFFFCF5, 0xFFE6DFD0,
                Shader.TileMode.CLAMP));
        c.drawCircle(cx, cy, R, p);
        p.setShader(null);

        // minute ticks
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.BUTT);
        p.setColor(0xFF1A1A1A);
        for (int i = 0; i < 60; i++) {
            boolean five = i % 5 == 0;
            p.setStrokeWidth(five ? R * 0.035f : R * 0.01f);
            float r1 = R * 0.93f, r0 = five ? R * 0.8f : R * 0.89f;
            double a = Math.toRadians(i * 6);
            float sx = (float) Math.sin(a), sy = (float) -Math.cos(a);
            c.drawLine(cx + sx * r0, cy + sy * r0, cx + sx * r1, cy + sy * r1, p);
        }

        // numerals
        text.setTypeface(font("serif", Typeface.NORMAL));
        text.setColor(0xFF1A1A1A);
        text.setTextSize(R * 0.15f);
        for (int i = 1; i <= 12; i++) {
            double a = Math.toRadians(i * 30);
            float rr = R * 0.66f;
            float x = cx + (float) Math.sin(a) * rr;
            float y = cy - (float) Math.cos(a) * rr;
            c.drawText(String.valueOf(i), x, centerBaseline(text, y), text);
        }

        text.setTypeface(font("sans-serif-condensed", Typeface.BOLD));
        text.setLetterSpacing(0.3f);
        text.setTextSize(R * 0.055f);
        text.setColor(0xFF7A6F60);
        c.drawText("CLOCKY", cx, cy - R * 0.3f, text);
        if (s.dateInClock) {
            String d = (s.dayName.length() > 3 ? s.dayName.substring(0, 3) : s.dayName).toUpperCase()
                    + "  " + s.dayOfMonth;
            text.setTextSize(R * 0.07f);
            text.setColor(0xFF3A342C);
            float tw = text.measureText(d);
            RectF box = new RectF(cx - tw / 2f - R * 0.05f, cy + R * 0.3f, cx + tw / 2f + R * 0.03f,
                    cy + R * 0.42f);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(R * 0.008f);
            p.setColor(0xFF9A8F80);
            c.drawRect(box, p);
            c.drawText(d, cx, centerBaseline(text, box.centerY()), text);
        }
        text.setLetterSpacing(0f);
        if (!s.use24h) {
            text.setTextSize(R * 0.06f);
            text.setColor(0xFF7A6F60);
            c.drawText(s.ampm(), cx, cy + R * 0.22f, text);
        }
    }

    private void drawNeonFace(Canvas c, float cx, float cy, float R, ClockState s) {
        int col = s.color;
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(R * 0.012f);
        p.setColor(col);
        p.setShadowLayer(R * 0.05f, 0, 0, col);
        c.drawCircle(cx, cy, R, p);
        p.clearShadowLayer();

        p.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 60; i++) {
            boolean five = i % 5 == 0;
            p.setStrokeWidth(five ? R * 0.02f : R * 0.007f);
            p.setColor(five ? col : withAlpha(col, 90));
            if (five) p.setShadowLayer(R * 0.03f, 0, 0, col);
            else p.clearShadowLayer();
            float r1 = R * 0.92f, r0 = five ? R * 0.82f : R * 0.88f;
            double a = Math.toRadians(i * 6);
            float sx = (float) Math.sin(a), sy = (float) -Math.cos(a);
            c.drawLine(cx + sx * r0, cy + sy * r0, cx + sx * r1, cy + sy * r1, p);
        }
        p.clearShadowLayer();

        // seconds progress ring
        if (s.showSeconds) {
            p.setStrokeWidth(R * 0.012f);
            p.setColor(withAlpha(col, 120));
            RectF ring = new RectF(cx - R * 1.06f, cy - R * 1.06f, cx + R * 1.06f, cy + R * 1.06f);
            c.drawArc(ring, -90, s.secondsF() * 6f, false, p);
        }

        text.setTypeface(font("sans-serif-thin", Typeface.NORMAL));
        text.setColor(0xFFFFFFFF);
        text.setTextSize(R * 0.2f);
        text.setShadowLayer(R * 0.03f, 0, 0, col);
        String[] nums = {"12", "3", "6", "9"};
        for (int i = 0; i < 4; i++) {
            double a = Math.toRadians(i * 90);
            float rr = R * 0.66f;
            c.drawText(nums[i], cx + (float) Math.sin(a) * rr,
                    centerBaseline(text, cy - (float) Math.cos(a) * rr), text);
        }
        text.clearShadowLayer();

        if (s.dateInClock || !s.use24h) {
            text.setTypeface(font("sans-serif-light", Typeface.NORMAL));
            text.setLetterSpacing(0.2f);
            text.setColor(withAlpha(col, 220));
            String d = s.dateInClock ? s.shortDate.toUpperCase() : "";
            if (!s.use24h) d = d.length() > 0 ? d + "  " + s.ampm() : s.ampm();
            fitText(text, d, R * 0.7f, R * 0.06f);
            c.drawText(d, cx, cy + R * 0.32f, text);
            if (s.dateInClock) {
                text.setTextSize(text.getTextSize() * 0.8f);
                text.setColor(withAlpha(col, 140));
                c.drawText(s.dayName.toUpperCase(), cx, cy - R * 0.28f, text);
            }
            text.setLetterSpacing(0f);
        }
        // subtle inner glow
        bg.setShader(new RadialGradient(cx, cy, R, withAlpha(col, 0), withAlpha(col, 30),
                Shader.TileMode.CLAMP));
        c.drawCircle(cx, cy, R, bg);
    }
}
