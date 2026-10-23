package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import com.clocky.app.ClockState;

/** Starship HUD: rotating rings, tick scales and telemetry readouts. */
public class SciFiHudTheme extends ClockTheme {

    private final Paint bg = new Paint();
    private final Paint grid = new Paint();
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mono = new Paint(Paint.ANTI_ALIAS_FLAG);

    public SciFiHudTheme() {
        main.setTypeface(font("monospace", Typeface.BOLD));
        main.setTextAlign(Paint.Align.CENTER);
        mono.setTypeface(font("monospace", Typeface.NORMAL));
        ring.setStyle(Paint.Style.STROKE);
    }

    @Override public String id() { return "scifi"; }
    @Override public String name() { return "Sci-Fi HUD"; }
    @Override public boolean supportsColor() { return true; }
    @Override public int defaultColorIndex() { return 5; }
    @Override public boolean animated(ClockState s) { return true; }

    @Override
    protected Typeface auxTypeface() {
        return font("monospace", Typeface.NORMAL);
    }

    @Override
    public void drawBackground(Canvas c, RectF f, ClockState s) {
        bg.setShader(new RadialGradient(f.centerX(), f.centerY(), Math.max(f.width(), f.height()) * 0.7f,
                blend(0xFF020A12, s.color, 0.12f), 0xFF010307, Shader.TileMode.CLAMP));
        c.drawRect(f, bg);
        float step = Math.min(f.width(), f.height()) / 16f;
        grid.setColor(withAlpha(s.color, 14));
        grid.setStrokeWidth(1f);
        for (float x = f.left + (f.width() % step) / 2f; x < f.right; x += step) c.drawLine(x, f.top, x, f.bottom, grid);
        for (float y = f.top + (f.height() % step) / 2f; y < f.bottom; y += step) c.drawLine(f.left, y, f.right, y, grid);
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        int col = s.color;
        float t = s.anim / 1000f;
        float cx = r.centerX(), cy = r.centerY();
        float R = Math.min(r.width(), r.height()) * 0.43f;
        float sw = Math.max(1.5f, R * 0.008f);

        // corner brackets
        ring.setPathEffect(null);
        ring.setColor(withAlpha(col, 150));
        ring.setStrokeWidth(sw * 1.5f);
        float bl = Math.min(r.width(), r.height()) * 0.06f, m = bl * 0.5f;
        c.drawLine(r.left + m, r.top + m, r.left + m + bl, r.top + m, ring);
        c.drawLine(r.left + m, r.top + m, r.left + m, r.top + m + bl, ring);
        c.drawLine(r.right - m, r.top + m, r.right - m - bl, r.top + m, ring);
        c.drawLine(r.right - m, r.top + m, r.right - m, r.top + m + bl, ring);
        c.drawLine(r.left + m, r.bottom - m, r.left + m + bl, r.bottom - m, ring);
        c.drawLine(r.left + m, r.bottom - m, r.left + m, r.bottom - m - bl, ring);
        c.drawLine(r.right - m, r.bottom - m, r.right - m - bl, r.bottom - m, ring);
        c.drawLine(r.right - m, r.bottom - m, r.right - m, r.bottom - m - bl, ring);

        // outer tick scale, the current second lit
        ring.setStrokeCap(Paint.Cap.BUTT);
        for (int i = 0; i < 60; i++) {
            boolean five = i % 5 == 0;
            boolean cur = i == s.second && s.showSeconds;
            boolean passed = s.showSeconds && i <= s.second;
            ring.setStrokeWidth(five ? sw * 2.2f : sw);
            ring.setColor(cur ? 0xFFFFFFFF : withAlpha(col, passed ? 220 : 70));
            if (cur) ring.setShadowLayer(sw * 4, 0, 0, col);
            double a = Math.toRadians(i * 6);
            float r0 = R * (five ? 0.93f : 0.96f), r1 = R;
            float sx = (float) Math.sin(a), sy = (float) -Math.cos(a);
            c.drawLine(cx + sx * r0, cy + sy * r0, cx + sx * r1, cy + sy * r1, ring);
            if (cur) ring.clearShadowLayer();
        }

        // minute progress arc
        RectF a1 = new RectF(cx - R * 1.05f, cy - R * 1.05f, cx + R * 1.05f, cy + R * 1.05f);
        ring.setStrokeWidth(sw * 1.2f);
        ring.setColor(withAlpha(col, 60));
        c.drawCircle(cx, cy, R * 1.05f, ring);
        ring.setColor(col);
        ring.setShadowLayer(sw * 3, 0, 0, col);
        c.drawArc(a1, -90, (s.minute + s.secondsF() / 60f) * 6f, false, ring);
        ring.clearShadowLayer();

        // rotating segmented ring
        float r2 = R * 0.86f;
        ring.setStrokeWidth(sw * 4);
        ring.setColor(withAlpha(col, 110));
        float circ = (float) (2 * Math.PI * r2);
        ring.setPathEffect(new DashPathEffect(new float[]{circ / 48f * 0.7f, circ / 48f * 0.3f}, 0));
        c.save();
        c.rotate(t * 12f, cx, cy);
        c.drawCircle(cx, cy, r2, ring);
        c.restore();

        // counter-rotating thin arcs
        ring.setPathEffect(null);
        ring.setStrokeWidth(sw * 1.2f);
        ring.setColor(withAlpha(col, 180));
        float r3 = R * 0.78f;
        RectF a3 = new RectF(cx - r3, cy - r3, cx + r3, cy + r3);
        float rot = -t * 25f;
        for (int i = 0; i < 3; i++) c.drawArc(a3, rot + i * 120, 70, false, ring);

        // hour hand marker on the ring
        float hourAngle = ((s.hour24 % 12) + s.minute / 60f) * 30f;
        double ha = Math.toRadians(hourAngle);
        main.setColor(col);
        ring.setStyle(Paint.Style.FILL);
        ring.setColor(col);
        ring.setShadowLayer(sw * 4, 0, 0, col);
        c.drawCircle(cx + (float) Math.sin(ha) * r3, cy - (float) Math.cos(ha) * r3, sw * 3.5f, ring);
        ring.clearShadowLayer();
        ring.setStyle(Paint.Style.STROKE);

        // centre time
        String time = s.hhPadded() + ":" + s.mm();
        fitText(main, time, R * 1.25f, R * 0.32f);
        main.setColor(0xFFFFFFFF);
        main.setShadowLayer(R * 0.04f, 0, 0, col);
        c.drawText(time, cx, centerBaseline(main, cy - R * 0.04f), main);
        main.clearShadowLayer();

        mono.setTextAlign(Paint.Align.CENTER);
        mono.setColor(col);
        StringBuilder sub = new StringBuilder();
        if (s.showSeconds) sub.append("SEC ").append(s.ss());
        if (!s.use24h) {
            if (sub.length() > 0) sub.append("  //  ");
            sub.append(s.ampm());
        }
        if (sub.length() > 0) {
            mono.setTextSize(R * 0.08f);
            c.drawText(sub.toString(), cx, cy + R * 0.25f, mono);
        }
        if (s.dateInClock) {
            mono.setColor(withAlpha(col, 180));
            String d = s.shortDate.toUpperCase() + " " + s.year;
            fitText(mono, d, R * 0.9f, R * 0.055f);
            c.drawText(d, cx, cy - R * 0.33f, mono);
        }

        // side telemetry if there is room
        float sideW = (r.width() - 2.2f * R) / 2f;
        if (sideW > R * 0.45f) {
            mono.setTextSize(Math.min(R * 0.06f, sideW * 0.09f));
            mono.setColor(withAlpha(col, 200));
            float lh = mono.getTextSize() * 1.7f;
            String[] left = {
                    "SYS.CLK  NOMINAL",
                    "DAY      " + three(s.dayOfYear),
                    "WEEK     " + ClockState.two(s.weekOfYear),
                    "CYCLE    " + s.year,
            };
            String pwr = s.battery >= 0 ? s.battery + "%" + (s.charging ? " +" : "") : "--";
            String[] right = {
                    "PWR   " + pwr,
                    "ALARM " + (s.nextAlarm != null ? s.nextAlarm : "NONE"),
                    "UTC   " + utcOffset(),
                    "SYNC  " + (s.second % 2 == 0 ? "■" : "□"),
            };
            mono.setTextAlign(Paint.Align.LEFT);
            float lx = r.left + sideW * 0.15f;
            float y0 = cy - lh * 1.5f;
            for (int i = 0; i < left.length; i++) c.drawText(left[i], lx, y0 + i * lh, mono);
            mono.setTextAlign(Paint.Align.RIGHT);
            float rx = r.right - sideW * 0.15f;
            for (int i = 0; i < right.length; i++) c.drawText(right[i], rx, y0 + i * lh, mono);
            // scanning bar under the readouts
            ring.setStrokeWidth(sw);
            ring.setColor(withAlpha(col, 80));
            float by = y0 + lh * 3.8f;
            c.drawLine(lx, by, lx + sideW * 0.7f, by, ring);
            ring.setColor(col);
            float k = (t * 0.5f) % 1f;
            c.drawLine(lx + sideW * 0.7f * k, by, lx + sideW * 0.7f * Math.min(1f, k + 0.15f), by, ring);
        }
    }

    private static String three(int v) {
        return v < 10 ? "00" + v : (v < 100 ? "0" + v : String.valueOf(v));
    }

    private static String utcOffset() {
        int off = java.util.TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 60000;
        String sign = off < 0 ? "-" : "+";
        off = Math.abs(off);
        return sign + ClockState.two(off / 60) + ":" + ClockState.two(off % 60);
    }
}
