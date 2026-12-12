package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import com.clocky.app.ClockState;

import java.util.Calendar;

/** Snowy night, twinkling string lights, a little tree, and a countdown to Christmas. */
public class ChristmasTheme extends ClockTheme {

    private static final int[] BULBS = {0xFFFF3B3B, 0xFF3BFF6A, 0xFFFFD23B, 0xFF3BA8FF, 0xFFFF7AE0};

    private final Paint sky = new Paint();
    private final Paint snow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wire = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bulb = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tree = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TimeLayout layout = new TimeLayout();

    public ChristmasTheme() {
        main.setTypeface(font("serif", Typeface.BOLD));
        main.setFontFeatureSettings("lnum");
        small.setTypeface(font("serif", Typeface.BOLD));
        date.setTypeface(font("serif", Typeface.ITALIC));
        date.setLetterSpacing(0.05f);
        wire.setStyle(Paint.Style.STROKE);
    }

    @Override public String id() { return "christmas"; }
    @Override public String name() { return "Christmas"; }
    @Override public boolean animated(ClockState s) { return true; }
    @Override protected int auxColor(ClockState s) { return 0xFFFFF4E0; }
    @Override protected Typeface auxTypeface() { return font("serif", Typeface.NORMAL); }

    @Override
    public void drawBackground(Canvas c, RectF f, ClockState s) {
        sky.setShader(new LinearGradient(0, f.top, 0, f.bottom, 0xFF071A33, 0xFF12385A, Shader.TileMode.CLAMP));
        c.drawRect(f, sky);
        float m = Math.min(f.width(), f.height());
        float t = s.anim / 1000f;

        // snowy ground with a gentle drift
        float ground = f.bottom - f.height() * 0.12f;
        Path g = new Path();
        g.moveTo(f.left, f.bottom);
        g.lineTo(f.left, ground);
        g.quadTo(f.left + f.width() * 0.3f, ground - m * 0.06f, f.centerX(), ground);
        g.quadTo(f.left + f.width() * 0.75f, ground + m * 0.05f, f.right, ground - m * 0.03f);
        g.lineTo(f.right, f.bottom);
        g.close();
        snow.setColor(0xFFEAF4FF);
        c.drawPath(g, snow);

        // tree in the corner
        float tx = f.left + f.width() * 0.12f, tb = ground + m * 0.01f, th = m * 0.42f;
        tree.setColor(0xFF5A3A1E);
        c.drawRect(tx - m * 0.02f, tb - th * 0.12f, tx + m * 0.02f, tb, tree);
        tree.setColor(0xFF1F6B34);
        for (int i = 0; i < 3; i++) {
            float top = tb - th * (1f - i * 0.25f);
            float bot = tb - th * (0.1f + (2 - i) * 0.12f) + th * 0.02f;
            float half = th * (0.18f + i * 0.08f);
            Path tri = new Path();
            tri.moveTo(tx, top);
            tri.lineTo(tx + half, bot);
            tri.lineTo(tx - half, bot);
            tri.close();
            c.drawPath(tri, tree);
        }
        // tree ornaments
        for (int i = 0; i < 9; i++) {
            float k = 0.25f + 0.65f * rand(i * 3 + 40);
            float half = th * 0.34f * k;
            float ox = tx + (rand(i * 3 + 41) * 2 - 1) * half * 0.8f;
            float oy = tb - th * (1f - k * 0.88f);
            boolean on = Math.sin(t * 2 + i * 1.3) > -0.3;
            int col = BULBS[i % BULBS.length];
            bulb.setColor(on ? col : blend(col, 0xFF000000, 0.5f));
            bulb.setShadowLayer(on ? m * 0.015f : 0, 0, 0, col);
            c.drawCircle(ox, oy, m * 0.009f, bulb);
        }
        bulb.clearShadowLayer();
        drawStar(c, tx, tb - th - m * 0.01f, m * 0.03f, 0xFFFFE066, t);

        // string lights sagging across the top
        int strands = 3;
        float sw = Math.max(1.5f, m * 0.004f);
        wire.setStrokeWidth(sw);
        wire.setColor(0xFF0B140B);
        int idx = 0;
        for (int sIdx = 0; sIdx < strands; sIdx++) {
            float x0 = f.left + f.width() * sIdx / strands, x1 = f.left + f.width() * (sIdx + 1) / strands;
            float y0 = f.top + m * 0.03f, sag = m * 0.07f;
            Path w = new Path();
            w.moveTo(x0, y0);
            w.quadTo((x0 + x1) / 2f, y0 + sag * 2, x1, y0);
            c.drawPath(w, wire);
            int n = 7;
            for (int i = 1; i < n; i++, idx++) {
                float k = i / (float) n;
                float x = x0 + (x1 - x0) * k;
                float y = y0 + sag * 4 * k * (1 - k);
                int col = BULBS[idx % BULBS.length];
                float tw = 0.5f + 0.5f * (float) Math.sin(t * 2.2 + idx * 0.9);
                bulb.setColor(blend(blend(col, 0xFF000000, 0.55f), col, tw));
                bulb.setShadowLayer(m * 0.03f * tw, 0, 0, col);
                c.drawOval(new RectF(x - m * 0.009f, y + m * 0.006f, x + m * 0.009f, y + m * 0.034f), bulb);
                bulb.clearShadowLayer();
                bulb.setColor(0xFF2A2A2A);
                c.drawRect(x - m * 0.006f, y, x + m * 0.006f, y + m * 0.009f, bulb);
            }
        }

        // falling snow
        for (int i = 0; i < 140; i++) {
            float speed = 0.03f + rand(i * 4) * 0.06f;
            float y = (rand(i * 4 + 1) + t * speed) % 1.05f;
            float x = rand(i * 4 + 2) + 0.02f * (float) Math.sin(t * 0.8 + i);
            snow.setColor(withAlpha(0xFFFFFFFF, (int) (120 + 120 * rand(i * 4 + 3))));
            c.drawCircle(f.left + x * f.width(), f.top + y * f.height(), Math.max(1.5f, m * 0.0045f * (0.5f + rand(i * 4 + 3))), snow);
        }
    }

    private void drawStar(Canvas c, float cx, float cy, float r, int col, float t) {
        Path p = new Path();
        for (int i = 0; i < 10; i++) {
            double a = Math.PI * i / 5 - Math.PI / 2;
            float rr = i % 2 == 0 ? r : r * 0.45f;
            float x = cx + (float) Math.cos(a) * rr, y = cy + (float) Math.sin(a) * rr;
            if (i == 0) p.moveTo(x, y);
            else p.lineTo(x, y);
        }
        p.close();
        bulb.setColor(col);
        bulb.setShadowLayer(r * (0.6f + 0.4f * (float) Math.sin(t * 3)), 0, 0, col);
        c.drawPath(p, bulb);
        bulb.clearShadowLayer();
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        int days = daysUntilChristmas(s);
        String extra = days == 0 ? "Merry Christmas!" : days == 1 ? "1 day until Christmas"
                : days <= 60 ? days + " days until Christmas" : null;
        String d = s.dateInClock ? s.dateText : null;
        if (extra != null) d = d == null ? extra : d + "  •  " + extra;
        RectF area = new RectF(r.left + r.width() * 0.08f, r.top + r.height() * 0.06f, r.right, r.bottom);
        layout.measure(area, s, main, small, date, s.hhmm(), s.showSeconds ? s.ss() : null,
                s.use24h ? null : s.ampm(), d, 0.6f);
        main.setShader(new LinearGradient(0, layout.baseline - layout.timeCap, 0, layout.baseline,
                0xFFFFFFFF, 0xFFFFD6D6, Shader.TileMode.CLAMP));
        main.setShadowLayer(layout.timeCap * 0.12f, 0, 0, 0xFFFF2E2E);
        small.setColor(0xFFFFD23B);
        small.setShadowLayer(layout.timeCap * 0.06f, 0, 0, 0xFFFF8A00);
        date.setColor(0xFFE8FFE8);
        date.setShadowLayer(layout.timeCap * 0.05f, 0, 0, 0xFF1F9B44);
        layout.draw(c, main, small, date);
    }

    private static int daysUntilChristmas(ClockState s) {
        Calendar now = Calendar.getInstance();
        now.setTimeInMillis(s.now);
        Calendar x = (Calendar) now.clone();
        x.set(Calendar.MONTH, Calendar.DECEMBER);
        x.set(Calendar.DAY_OF_MONTH, 25);
        if (now.get(Calendar.DAY_OF_YEAR) > x.get(Calendar.DAY_OF_YEAR)) {
            x.add(Calendar.YEAR, 1);
        }
        int diff = 0;
        Calendar walk = (Calendar) now.clone();
        while (walk.get(Calendar.YEAR) != x.get(Calendar.YEAR)
                || walk.get(Calendar.DAY_OF_YEAR) != x.get(Calendar.DAY_OF_YEAR)) {
            walk.add(Calendar.DAY_OF_YEAR, 1);
            if (++diff > 400) break;
        }
        return diff;
    }
}
