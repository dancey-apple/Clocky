package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import com.clocky.app.ClockState;

/** 90s kids TV: loud orange, an orange splat, and green slime oozing down the screen. */
public class NickelodeonTheme extends ClockTheme {

    private static final int ORANGE = 0xFFFF7A00;
    private static final int SLIME = 0xFF8BE000;

    private final Paint bg = new Paint();
    private final Paint shape = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint slime = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint splat = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint outline = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TimeLayout layout = new TimeLayout();

    public NickelodeonTheme() {
        Typeface t = font("sans-serif-black", Typeface.NORMAL);
        main.setTypeface(t);
        main.setFontFeatureSettings("tnum");
        outline.setTypeface(t);
        outline.setFontFeatureSettings("tnum");
        outline.setStyle(Paint.Style.STROKE);
        outline.setStrokeJoin(Paint.Join.ROUND);
        small.setTypeface(t);
        date.setTypeface(t);
        date.setLetterSpacing(0.1f);
    }

    @Override public String id() { return "nick"; }
    @Override public String name() { return "Nickelodeon"; }
    @Override public boolean animated(ClockState s) { return true; }
    @Override protected int auxColor(ClockState s) { return 0xFFFFFFFF; }
    @Override protected Typeface auxTypeface() { return font("sans-serif-black", Typeface.NORMAL); }

    @Override
    public void drawBackground(Canvas c, RectF f, ClockState s) {
        bg.setShader(new LinearGradient(f.left, f.top, f.right, f.bottom, 0xFF7A2BD9, 0xFF2B0E6B, Shader.TileMode.CLAMP));
        c.drawRect(f, bg);
        float m = Math.min(f.width(), f.height());
        float t = s.anim / 1000f;
        // floating 90s doodles: squiggles, triangles, circles
        int[] cols = {0xFF00E5FF, 0xFFFFE600, 0xFFFF3FA4, 0xFF8BE000};
        shape.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 14; i++) {
            float x = f.left + rand(i * 6) * f.width();
            float y = f.top + ((rand(i * 6 + 1) + t * 0.01f * (0.5f + rand(i * 6 + 2))) % 1f) * f.height();
            float sz = m * (0.03f + 0.03f * rand(i * 6 + 3));
            float rot = t * 20 * (rand(i * 6 + 4) - 0.5f) + i * 40;
            shape.setColor(withAlpha(cols[i % 4], 140));
            c.save();
            c.rotate(rot, x, y);
            switch (i % 3) {
                case 0:
                    shape.setStyle(Paint.Style.STROKE);
                    shape.setStrokeWidth(sz * 0.25f);
                    Path z = new Path();
                    z.moveTo(x - sz, y);
                    z.cubicTo(x - sz * 0.5f, y - sz, x, y + sz, x + sz * 0.5f, y);
                    z.cubicTo(x + sz * 0.7f, y - sz * 0.5f, x + sz, y, x + sz * 1.2f, y);
                    c.drawPath(z, shape);
                    break;
                case 1:
                    shape.setStyle(Paint.Style.FILL);
                    Path tri = new Path();
                    tri.moveTo(x, y - sz);
                    tri.lineTo(x + sz, y + sz * 0.8f);
                    tri.lineTo(x - sz, y + sz * 0.8f);
                    tri.close();
                    c.drawPath(tri, shape);
                    break;
                default:
                    shape.setStyle(Paint.Style.STROKE);
                    shape.setStrokeWidth(sz * 0.25f);
                    c.drawCircle(x, y, sz * 0.7f, shape);
            }
            c.restore();
        }
        shape.setStyle(Paint.Style.FILL);

        // slime oozing from the top edge with drips that stretch and fall
        slime.setShader(new LinearGradient(0, f.top, 0, f.top + m * 0.3f, 0xFFB4FF2E, 0xFF5DB800, Shader.TileMode.CLAMP));
        Path p = new Path();
        p.moveTo(f.left, f.top);
        int n = 9;
        float seg = f.width() / n;
        for (int i = 0; i < n; i++) {
            float x0 = f.left + i * seg;
            float len = m * (0.05f + 0.16f * (0.5f + 0.5f * (float) Math.sin(t * 0.5 + i * 1.9)));
            float w = seg * 0.35f;
            p.lineTo(x0 + seg * 0.5f - w, f.top + m * 0.05f);
            p.cubicTo(x0 + seg * 0.5f - w * 0.4f, f.top + m * 0.05f, x0 + seg * 0.5f - w * 0.45f, f.top + len,
                    x0 + seg * 0.5f, f.top + len + w * 0.3f);
            p.cubicTo(x0 + seg * 0.5f + w * 0.45f, f.top + len, x0 + seg * 0.5f + w * 0.4f, f.top + m * 0.05f,
                    x0 + seg * 0.5f + w, f.top + m * 0.05f);
            p.lineTo(x0 + seg, f.top + m * 0.05f);
        }
        p.lineTo(f.right, f.top);
        p.close();
        slime.setShadowLayer(m * 0.01f, 0, m * 0.006f, 0x66000000);
        c.drawPath(p, slime);
        slime.clearShadowLayer();
        // falling blobs
        slime.setShader(null);
        slime.setColor(SLIME);
        for (int i = 0; i < n; i++) {
            float cyc = (t * 0.25f + rand(i * 9)) % 1f;
            float x = f.left + i * seg + seg * 0.5f;
            float y = f.top + m * 0.25f + cyc * f.height();
            c.drawCircle(x, y, m * 0.012f * (1f - cyc * 0.4f), slime);
        }
        // shine on the slime edge
        slime.setColor(0x55FFFFFF);
        c.drawRect(f.left, f.top, f.right, f.top + m * 0.012f, slime);
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        float m = Math.min(r.width(), r.height());
        RectF area = new RectF(r.left, r.top + m * 0.12f, r.right, r.bottom);
        layoutStandard(layout, area, s, main, small, date, 0.5f);
        if (layout.date != null) layout.date = layout.date.toUpperCase();

        // orange splat behind the time
        float cx = area.centerX(), cy = (layout.top + layout.bottom) / 2f;
        float rx = (layout.sideX - layout.left + small.measureText("00")) * 0.62f + layout.timeCap * 0.3f;
        float ry = (layout.bottom - layout.top) * 0.6f + layout.timeCap * 0.45f;
        Path sp = new Path();
        int pts = 22;
        for (int i = 0; i <= pts; i++) {
            double a = Math.PI * 2 * i / pts;
            float k = 0.82f + 0.3f * rand(i % pts + 77) + (i % 2 == 0 ? 0.1f : 0f);
            float x = cx + (float) Math.cos(a) * rx * k, y = cy + (float) Math.sin(a) * ry * k;
            if (i == 0) sp.moveTo(x, y);
            else {
                double am = Math.PI * 2 * (i - 0.5) / pts;
                float km = 0.75f + 0.15f * rand(i + 300);
                sp.quadTo(cx + (float) Math.cos(am) * rx * km, cy + (float) Math.sin(am) * ry * km, x, y);
            }
        }
        sp.close();
        splat.setColor(ORANGE);
        splat.setShadowLayer(m * 0.03f, m * 0.01f, m * 0.015f, 0x88000000);
        c.drawPath(sp, splat);
        splat.clearShadowLayer();
        // a couple of splash dots
        for (int i = 0; i < 5; i++) {
            double a = rand(i + 500) * Math.PI * 2;
            float d = 1.15f + 0.2f * rand(i + 510);
            c.drawCircle(cx + (float) Math.cos(a) * rx * d, cy + (float) Math.sin(a) * ry * d,
                    m * (0.012f + 0.015f * rand(i + 520)), splat);
        }

        float sw = layout.timeCap * 0.1f;
        outline.setTextSize(main.getTextSize());
        outline.setStrokeWidth(sw);
        outline.setColor(0xFF2B0E6B);
        c.drawText(layout.time, layout.left, layout.baseline, outline);
        main.setColor(0xFFFFFFFF);
        small.setColor(0xFFFFFFFF);
        date.setColor(0xFFFFFFFF);
        date.setShadowLayer(sw * 0.5f, sw * 0.2f, sw * 0.2f, 0xFF2B0E6B);
        small.setShadowLayer(sw * 0.4f, 0, 0, 0xFF2B0E6B);
        layout.draw(c, main, small, date);
    }
}
