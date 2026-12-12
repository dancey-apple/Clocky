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

/** Cheetah-print orange, crunchy puffs and cheese dust, with puffy cheesy digits. */
public class CheetosTheme extends ClockTheme {

    private final Paint bg = new Paint();
    private final Paint spot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint puff = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dust = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint outline = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TimeLayout layout = new TimeLayout();

    public CheetosTheme() {
        Typeface t = font("sans-serif-black", Typeface.ITALIC);
        main.setTypeface(t);
        main.setFontFeatureSettings("tnum");
        outline.setTypeface(t);
        outline.setFontFeatureSettings("tnum");
        outline.setStyle(Paint.Style.STROKE);
        outline.setStrokeJoin(Paint.Join.ROUND);
        small.setTypeface(t);
        date.setTypeface(font("sans-serif-black", Typeface.NORMAL));
        date.setLetterSpacing(0.15f);
    }

    @Override public String id() { return "cheetos"; }
    @Override public String name() { return "Cheetos"; }
    @Override public boolean animated(ClockState s) { return true; }
    @Override protected int auxColor(ClockState s) { return 0xFFFFF3C4; }
    @Override protected Typeface auxTypeface() { return font("sans-serif-black", Typeface.NORMAL); }

    @Override
    public void drawBackground(Canvas c, RectF f, ClockState s) {
        bg.setShader(new RadialGradient(f.centerX(), f.centerY(), Math.max(f.width(), f.height()) * 0.7f,
                0xFFFF9A1F, 0xFFD9480F, Shader.TileMode.CLAMP));
        c.drawRect(f, bg);
        float m = Math.min(f.width(), f.height());
        // cheetah spots: dark ring with a lighter centre
        for (int i = 0; i < 70; i++) {
            float x = f.left + rand(i * 7) * f.width();
            float y = f.top + rand(i * 7 + 1) * f.height();
            float r = m * (0.018f + 0.022f * rand(i * 7 + 2));
            float a = rand(i * 7 + 3) * 360f;
            c.save();
            c.rotate(a, x, y);
            spot.setColor(0x66401A05);
            c.drawOval(new RectF(x - r * 1.3f, y - r, x + r * 1.3f, y + r), spot);
            spot.setColor(0x55C2560E);
            c.drawOval(new RectF(x - r * 0.7f, y - r * 0.45f, x + r * 0.7f, y + r * 0.45f), spot);
            c.restore();
        }
        // a few puffs tumbling slowly
        float t = s.anim / 1000f;
        for (int i = 0; i < 7; i++) {
            float x = f.left + ((rand(i * 11) + t * 0.01f * (0.5f + rand(i * 11 + 1))) % 1.2f - 0.1f) * f.width();
            float y = f.top + f.height() * (0.12f + 0.76f * rand(i * 11 + 2));
            float len = m * (0.1f + 0.06f * rand(i * 11 + 3));
            drawPuff(c, x, y, len, t * (10 + 20 * rand(i)) + i * 50);
        }
        // cheese dust
        for (int i = 0; i < 220; i++) {
            float y = (rand(i * 3 + 1) + t * 0.01f * (0.3f + rand(i * 3 + 2))) % 1f;
            dust.setColor(i % 3 == 0 ? 0x88FFE08A : 0x66FF7A00);
            c.drawCircle(f.left + rand(i * 3) * f.width(), f.top + y * f.height(),
                    Math.max(1f, m * 0.003f * (0.5f + rand(i))), dust);
        }
    }

    /** A crooked, knobbly puff. */
    private void drawPuff(Canvas c, float x, float y, float len, float angle) {
        c.save();
        c.rotate(angle, x, y);
        Path p = new Path();
        int n = 7;
        for (int i = 0; i <= n; i++) {
            float k = i / (float) n;
            float px = x - len / 2f + len * k;
            float py = y + (float) Math.sin(k * 5 + x) * len * 0.08f;
            p.addCircle(px, py, len * (0.11f + 0.04f * rand((int) (x + i))), Path.Direction.CW);
        }
        puff.setShader(new LinearGradient(0, y - len * 0.2f, 0, y + len * 0.2f, 0xFFFFB347, 0xFFE0620C,
                Shader.TileMode.CLAMP));
        puff.setShadowLayer(len * 0.06f, len * 0.02f, len * 0.04f, 0x66000000);
        c.drawPath(p, puff);
        puff.clearShadowLayer();
        c.restore();
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        layoutStandard(layout, r, s, main, small, date, 0.6f);
        if (layout.date != null) layout.date = layout.date.toUpperCase();
        float sw = layout.timeCap * 0.16f;
        // thick knobbly outline: a dark stroke, then a rough lighter crust
        outline.setTextSize(main.getTextSize());
        outline.setStrokeWidth(sw);
        outline.setColor(0xFF5A1E02);
        outline.setShadowLayer(sw * 0.5f, sw * 0.25f, sw * 0.35f, 0x88000000);
        c.drawText(layout.time, layout.left, layout.baseline, outline);
        outline.clearShadowLayer();
        outline.setStrokeWidth(sw * 0.55f);
        outline.setColor(0xFFFFD27A);
        c.drawText(layout.time, layout.left, layout.baseline, outline);

        main.setShader(new LinearGradient(0, layout.baseline - layout.timeCap, 0, layout.baseline,
                new int[]{0xFFFFE08A, 0xFFFF9F1C, 0xFFE85D04}, null, Shader.TileMode.CLAMP));
        small.setColor(0xFFFFF3C4);
        small.setShadowLayer(sw * 0.3f, 0, 0, 0xFF5A1E02);
        date.setColor(0xFFFFF3C4);
        date.setShadowLayer(sw * 0.25f, 0, sw * 0.1f, 0xFF5A1E02);
        layout.draw(c, main, small, date);

        // cheese-dust speckle over the digits
        c.save();
        c.clipRect(layout.left, layout.baseline - layout.timeCap * 1.1f, layout.left + layout.timeW,
                layout.baseline + layout.timeCap * 0.1f);
        for (int i = 0; i < 160; i++) {
            dust.setColor(i % 2 == 0 ? 0x55FFF5C0 : 0x44B04000);
            c.drawCircle(layout.left + rand(i * 5 + 900) * layout.timeW,
                    layout.baseline - rand(i * 5 + 901) * layout.timeCap,
                    layout.timeCap * 0.015f * (0.5f + rand(i * 5 + 902)), dust);
        }
        c.restore();
    }
}
