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

/** Sewer brick wall, glowing ooze, and comic-book green digits in four bandana colours. */
public class NinjaTurtlesTheme extends ClockTheme {

    private static final int GREEN = 0xFF5FBF2A;
    private static final int[] MASKS = {0xFF1F6FE0, 0xFFE02424, 0xFFFF8A00, 0xFF8E3BD9};

    private final Paint brick = new Paint();
    private final Paint mortar = new Paint();
    private final Paint ooze = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mask = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);

    public NinjaTurtlesTheme() {
        Typeface t = font("sans-serif-black", Typeface.ITALIC);
        fill.setTypeface(t);
        stroke.setTypeface(t);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        stroke.setColor(0xFF0B1A05);
        fill.setTextAlign(Paint.Align.CENTER);
        stroke.setTextAlign(Paint.Align.CENTER);
        date.setTypeface(font("sans-serif-black", Typeface.NORMAL));
        date.setTextAlign(Paint.Align.CENTER);
        date.setLetterSpacing(0.12f);
    }

    @Override public String id() { return "tmnt"; }
    @Override public String name() { return "Ninja Turtles"; }
    @Override public boolean animated(ClockState s) { return true; }
    @Override protected int auxColor(ClockState s) { return 0xFF8CFF4A; }
    @Override protected Typeface auxTypeface() { return font("sans-serif-black", Typeface.NORMAL); }

    @Override
    public void drawBackground(Canvas c, RectF f, ClockState s) {
        c.drawColor(0xFF1A1512);
        float m = Math.min(f.width(), f.height());
        float bh = m * 0.07f, bw = bh * 2.2f;
        int row = 0;
        for (float y = f.top; y < f.bottom; y += bh, row++) {
            float off = (row % 2) * bw / 2f;
            int col = 0;
            for (float x = f.left - off; x < f.right; x += bw, col++) {
                float v = rand(row * 131 + col);
                brick.setColor(blend(0xFF3A2B22, 0xFF4F3A2C, v));
                c.drawRect(x + 2, y + 2, x + bw - 2, y + bh - 2, brick);
            }
        }
        mortar.setShader(new RadialGradient(f.centerX(), f.centerY(), Math.max(f.width(), f.height()) * 0.7f,
                0x00000000, 0xDD000000, Shader.TileMode.CLAMP));
        c.drawRect(f, mortar);

        // green ooze puddle at the bottom, gently pulsing
        float t = s.anim / 1000f;
        float pulse = 0.85f + 0.15f * (float) Math.sin(t * 1.5);
        ooze.setShader(new RadialGradient(f.centerX(), f.bottom, f.width() * 0.6f * pulse,
                0x997CFF2A, 0x007CFF2A, Shader.TileMode.CLAMP));
        c.drawRect(f, ooze);
        ooze.setShader(null);
        Path p = new Path();
        p.moveTo(f.left, f.bottom);
        int n = 12;
        for (int i = 0; i <= n; i++) {
            float x = f.left + f.width() * i / n;
            float h = m * (0.03f + 0.04f * (0.5f + 0.5f * (float) Math.sin(t * 1.2 + i * 1.7)));
            p.lineTo(x, f.bottom - h);
        }
        p.lineTo(f.right, f.bottom);
        p.close();
        ooze.setColor(0xFF6EE02A);
        c.drawPath(p, ooze);
        // drips from the top
        for (int i = 0; i < 7; i++) {
            float x = f.left + f.width() * (0.08f + 0.14f * i + rand(i) * 0.05f);
            float len = m * (0.04f + 0.1f * (0.5f + 0.5f * (float) Math.sin(t * 0.7 + i * 2.1)));
            float w = m * 0.018f;
            c.drawRoundRect(new RectF(x - w, f.top - w, x + w, f.top + len), w, w, ooze);
            c.drawCircle(x, f.top + len, w * 1.3f, ooze);
        }
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        String full = s.hh() + ":" + s.mm();
        boolean dateOn = s.dateInClock;
        String sub = "";
        if (s.showSeconds) sub = ":" + s.ss();
        if (!s.use24h) sub = sub + " " + s.ampm();
        sub = sub.trim();
        // the seconds/AM-PM tag is about 0.3x the digit size; leave room for it
        float tagShare = sub.length() > 0 ? 0.3f * sub.length() / Math.max(1f, full.length()) : 0f;
        fitText(fill, full, r.width() * 0.8f / (1f + tagShare), r.height() * (dateOn ? 0.4f : 0.5f));
        float size = fill.getTextSize();
        stroke.setTextSize(size);
        stroke.setStrokeWidth(size * 0.07f);
        float cap = capHeight(fill);
        float blockH = cap * (dateOn ? 1.7f : 1.25f);
        float baseline = r.centerY() - blockH / 2f + cap;

        // draw digit by digit so each gets its own bandana colour
        float total = fill.measureText(full);
        date.setTextSize(cap * 0.28f);
        float tagW = sub.length() > 0 ? date.measureText(sub) + cap * 0.06f : 0f;
        float x = r.centerX() - (total + tagW) / 2f;
        float startX = x;
        int digit = 0;
        for (int i = 0; i < full.length(); i++) {
            String ch = full.substring(i, i + 1);
            float w = fill.measureText(ch);
            float cx = x + w / 2f;
            if (!ch.equals(":")) {
                int mc = MASKS[digit++ % 4];
                // offset shadow
                fill.setColor(0xFF0B1A05);
                fill.clearShadowLayer();
                c.drawText(ch, cx + size * 0.04f, baseline + size * 0.04f, fill);
                fill.setShader(new LinearGradient(0, baseline - cap, 0, baseline, 0xFF9BE84A, 0xFF3E8E1A,
                        Shader.TileMode.CLAMP));
                c.drawText(ch, cx, baseline, fill);
                fill.setShader(null);
                c.drawText(ch, cx, baseline, stroke);
                // bandana band across the eyes
                float by = baseline - cap * 0.68f;
                float bh = cap * 0.16f;
                mask.setColor(mc);
                mask.setShadowLayer(bh * 0.4f, 0, bh * 0.2f, 0x88000000);
                c.drawRoundRect(new RectF(cx - w * 0.46f, by - bh / 2f, cx + w * 0.46f, by + bh / 2f), bh * 0.3f, bh * 0.3f, mask);
                mask.clearShadowLayer();
                mask.setColor(0xFFFFFFFF);
                c.drawOval(new RectF(cx - w * 0.22f, by - bh * 0.22f, cx - w * 0.08f, by + bh * 0.25f), mask);
                c.drawOval(new RectF(cx + w * 0.08f, by - bh * 0.22f, cx + w * 0.22f, by + bh * 0.25f), mask);
            } else {
                fill.setColor(0xFF8CFF4A);
                c.drawText(ch, cx, baseline, fill);
                c.drawText(ch, cx, baseline, stroke);
            }
            x += w;
        }

        if (sub.length() > 0) {
            date.setTextSize(cap * 0.28f);
            date.setColor(0xFFFFD23F);
            date.setTextAlign(Paint.Align.LEFT);
            c.drawText(sub, startX + total + cap * 0.06f, baseline, date);
            date.setTextAlign(Paint.Align.CENTER);
        }
        if (dateOn) {
            String d = s.dateText.toUpperCase();
            fitText(date, d, r.width() * 0.8f, cap * 0.2f);
            date.setColor(0xFFFFFFFF);
            date.setShadowLayer(cap * 0.03f, cap * 0.02f, cap * 0.02f, 0xFF000000);
            c.drawText(d, r.centerX(), baseline + cap * 0.45f, date);
            date.clearShadowLayer();
        }
    }
}
