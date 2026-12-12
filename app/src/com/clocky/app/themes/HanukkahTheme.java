package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import com.clocky.app.ClockState;

import java.lang.reflect.Method;

/**
 * Deep blue night with a silver and gold menorah. During Hanukkah the right number
 * of candles is lit for tonight; the rest of the year all eight burn.
 */
public class HanukkahTheme extends ClockTheme {

    private static final int GOLD = 0xFFFFD36B;
    private static final int SILVER = 0xFFDCE3EE;

    private final Paint sky = new Paint();
    private final Paint star = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint metal = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint candle = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint flame = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TimeLayout layout = new TimeLayout();

    private long nightCheckedDay = -1;
    private int night;

    public HanukkahTheme() {
        main.setTypeface(font("serif", Typeface.NORMAL));
        main.setFontFeatureSettings("lnum");
        small.setTypeface(font("serif", Typeface.NORMAL));
        date.setTypeface(font("serif", Typeface.ITALIC));
        date.setLetterSpacing(0.06f);
        metal.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override public String id() { return "hanukkah"; }
    @Override public String name() { return "Hanukkah"; }
    @Override public boolean animated(ClockState s) { return true; }
    @Override protected int auxColor(ClockState s) { return SILVER; }
    @Override protected Typeface auxTypeface() { return font("serif", Typeface.NORMAL); }

    @Override
    public void drawBackground(Canvas c, RectF f, ClockState s) {
        sky.setShader(new RadialGradient(f.centerX(), f.bottom, Math.max(f.width(), f.height()),
                0xFF1C3F8F, 0xFF060E2A, Shader.TileMode.CLAMP));
        c.drawRect(f, sky);
        float m = Math.min(f.width(), f.height());
        float t = s.anim / 1000f;
        for (int i = 0; i < 110; i++) {
            float tw = 0.5f + 0.5f * (float) Math.sin(t * (0.8f + rand(i * 3) * 2) + i);
            star.setColor(withAlpha(0xFFFFFFFF, (int) (50 + 160 * tw * rand(i * 3 + 1))));
            c.drawCircle(f.left + rand(i * 3 + 1) * f.width(), f.top + rand(i * 3 + 2) * f.height() * 0.8f,
                    Math.max(1f, m * 0.0025f * rand(i * 3)), star);
        }
        // faint Star of David watermark
        star.setStyle(Paint.Style.STROKE);
        star.setStrokeWidth(m * 0.006f);
        star.setColor(0x1AFFFFFF);
        float sr = m * 0.45f;
        float scx = f.centerX(), scy = f.top + f.height() * (s.split ? 0.25f : 0.4f);
        for (int k = 0; k < 2; k++) {
            Path tri = new Path();
            for (int i = 0; i < 3; i++) {
                double a = Math.PI * 2 * i / 3 - Math.PI / 2 + k * Math.PI;
                float x = scx + (float) Math.cos(a) * sr, y = scy + (float) Math.sin(a) * sr;
                if (i == 0) tri.moveTo(x, y);
                else tri.lineTo(x, y);
            }
            tri.close();
            c.drawPath(tri, star);
        }
        star.setStyle(Paint.Style.FILL);
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        float m = Math.min(r.width(), r.height());
        int n = currentNight(s);
        boolean holiday = n > 0;

        // menorah across the lower part of the clock area
        float mw = Math.min(r.width() * 0.8f, m * 1.5f);
        float baseY = r.bottom - r.height() * 0.1f;
        float armTop = baseY - m * 0.3f;
        float cx = r.centerX();
        float spacing = mw / 8f;
        metal.setShader(new LinearGradient(0, armTop, 0, baseY, GOLD, 0xFFB8862B, Shader.TileMode.CLAMP));
        metal.setStyle(Paint.Style.STROKE);
        metal.setStrokeWidth(m * 0.014f);
        for (int i = 1; i <= 4; i++) {
            float w = spacing * i;
            RectF arc = new RectF(cx - w, armTop - w * 0.95f, cx + w, armTop + w * 0.95f);
            c.drawArc(arc, 0, 180, false, metal);
        }
        metal.setStyle(Paint.Style.FILL);
        c.drawRect(cx - m * 0.012f, armTop - m * 0.04f, cx + m * 0.012f, baseY, metal);
        c.drawRoundRect(new RectF(cx - m * 0.12f, baseY - m * 0.025f, cx + m * 0.12f, baseY + m * 0.01f),
                m * 0.01f, m * 0.01f, metal);
        metal.setShader(null);

        // eight candles plus the raised shamash in the middle
        float t = s.anim / 1000f;
        float ch = m * 0.08f, cw = m * 0.018f;
        for (int i = -4; i <= 4; i++) {
            boolean shamash = i == 0;
            float x = cx + i * spacing;
            float top = shamash ? armTop - m * 0.04f - ch : armTop - ch;
            // one more candle each night, added from the right
            int pos = i < 0 ? i + 4 : i + 3;          // 0..7 for the eight branches
            boolean lit = shamash || !holiday || (7 - pos) < n;
            candle.setShader(new LinearGradient(x - cw, 0, x + cw, 0, 0xFF6FA8FF, 0xFFE8F0FF, Shader.TileMode.MIRROR));
            c.drawRoundRect(new RectF(x - cw / 2f, top, x + cw / 2f, top + ch), cw * 0.3f, cw * 0.3f, candle);
            if (lit) drawFlame(c, x, top, m, t + i * 0.37f);
        }

        // time above the menorah
        String d = s.dateInClock ? s.dateText : null;
        if (holiday) {
            String label = "Night " + n + " of Hanukkah";
            d = d == null ? label : d + "  •  " + label;
        }
        RectF area = new RectF(r.left, r.top, r.right, armTop - m * 0.16f);
        layout.measure(area, s, main, small, date, s.hhmm(), s.showSeconds ? s.ss() : null,
                s.use24h ? null : s.ampm(), d, 0.82f);
        main.setShader(new LinearGradient(0, layout.baseline - layout.timeCap, 0, layout.baseline,
                0xFFFFFFFF, SILVER, Shader.TileMode.CLAMP));
        main.setShadowLayer(layout.timeCap * 0.1f, 0, 0, 0xFF4F86FF);
        small.setColor(GOLD);
        date.setColor(SILVER);
        layout.draw(c, main, small, date);
    }

    private void drawFlame(Canvas c, float x, float top, float m, float t) {
        float flick = 1f + 0.12f * (float) Math.sin(t * 9) + 0.06f * (float) Math.sin(t * 23);
        float h = m * 0.045f * flick, w = m * 0.014f;
        float sway = (float) Math.sin(t * 3) * w * 0.3f;
        Path p = new Path();
        p.moveTo(x, top);
        p.cubicTo(x - w * 1.2f, top - h * 0.3f, x - w * 0.4f + sway, top - h * 0.8f, x + sway, top - h);
        p.cubicTo(x + w * 0.4f + sway, top - h * 0.8f, x + w * 1.2f, top - h * 0.3f, x, top);
        flame.setShader(new RadialGradient(x, top - h * 0.3f, h, 0xFFFFF7C2, 0xFFFF8A00, Shader.TileMode.CLAMP));
        flame.setShadowLayer(m * 0.03f, 0, 0, 0xFFFFA000);
        c.drawPath(p, flame);
        flame.clearShadowLayer();
    }

    /**
     * Night of Hanukkah (1..8) for this evening, or 0 outside the holiday. Uses the
     * platform's ICU Hebrew calendar via reflection (API 24+). After 6pm counts as the
     * next Hebrew day, since candles are lit at nightfall.
     */
    private int currentNight(ClockState s) {
        long day = (s.now + 6L * 3600 * 1000) / (24L * 3600 * 1000);
        if (day == nightCheckedDay) return night;
        nightCheckedDay = day;
        night = 0;
        try {
            Class<?> hc = Class.forName("android.icu.util.HebrewCalendar");
            Object cal = hc.newInstance();
            Method setTime = hc.getMethod("setTimeInMillis", long.class);
            Method get = hc.getMethod("get", int.class);
            long base = s.now + (s.hour24 >= 18 ? 24L * 3600 * 1000 : 0);
            for (int k = 0; k < 8; k++) {
                setTime.invoke(cal, base - k * 24L * 3600 * 1000);
                int month = (Integer) get.invoke(cal, 2);  // MONTH; KISLEV == 2
                int dom = (Integer) get.invoke(cal, 5);    // DATE
                if (month == 2 && dom == 25) {
                    night = k + 1;
                    break;
                }
            }
        } catch (Exception ignored) {
            night = 0;
        }
        return night;
    }
}
