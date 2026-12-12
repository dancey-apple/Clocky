package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import com.clocky.app.ClockState;

/** Soft cartoon backyard: sky blue, fluffy clouds, rolling hills, chunky friendly digits. */
public class BlueyTheme extends ClockTheme {

    private static final int NAVY = 0xFF2B4C7E;
    private static final int BLUE = 0xFF88CAFC;
    private static final int SAND = 0xFFEDCC6F;

    private final Paint sky = new Paint();
    private final Paint cloud = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint outline = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TimeLayout layout = new TimeLayout();

    public BlueyTheme() {
        Typeface t = font("sans-serif-black", Typeface.NORMAL);
        main.setTypeface(t);
        main.setFontFeatureSettings("tnum");
        outline.setTypeface(t);
        outline.setFontFeatureSettings("tnum");
        outline.setStyle(Paint.Style.STROKE);
        outline.setStrokeJoin(Paint.Join.ROUND);
        small.setTypeface(t);
        date.setTypeface(font("sans-serif-medium", Typeface.NORMAL));
        date.setLetterSpacing(0.08f);
    }

    @Override public String id() { return "bluey"; }
    @Override public String name() { return "Bluey"; }
    @Override public boolean animated(ClockState s) { return true; }
    @Override protected int auxColor(ClockState s) { return NAVY; }
    @Override protected Typeface auxTypeface() { return font("sans-serif-black", Typeface.NORMAL); }

    @Override
    public void drawBackground(Canvas c, RectF f, ClockState s) {
        float horizon = f.top + f.height() * (s.split ? 0.55f : 0.72f);
        sky.setShader(new LinearGradient(0, f.top, 0, horizon, 0xFF6FB8F5, 0xFFCDEBFF, Shader.TileMode.CLAMP));
        c.drawRect(f, sky);
        float m = Math.min(f.width(), f.height());
        float t = s.anim / 1000f;
        cloud.setColor(0xFFFFFFFF);
        for (int i = 0; i < 5; i++) {
            float speed = 0.004f + rand(i * 5) * 0.006f;
            float x = f.left + (((rand(i * 5 + 1) + t * speed) % 1.3f) - 0.15f) * f.width();
            float y = f.top + f.height() * (0.08f + 0.35f * rand(i * 5 + 2));
            float sz = m * (0.08f + 0.06f * rand(i * 5 + 3));
            c.drawCircle(x, y, sz, cloud);
            c.drawCircle(x - sz * 0.9f, y + sz * 0.3f, sz * 0.7f, cloud);
            c.drawCircle(x + sz * 0.9f, y + sz * 0.3f, sz * 0.75f, cloud);
            c.drawRoundRect(new RectF(x - sz * 1.6f, y + sz * 0.1f, x + sz * 1.6f, y + sz * 0.95f), sz * 0.4f, sz * 0.4f, cloud);
        }
        // two rolling hills and a big tree
        hill.setColor(0xFF9ED36A);
        Path h1 = new Path();
        h1.moveTo(f.left, f.bottom);
        h1.lineTo(f.left, horizon);
        h1.quadTo(f.left + f.width() * 0.3f, horizon - m * 0.12f, f.left + f.width() * 0.62f, horizon + m * 0.02f);
        h1.quadTo(f.left + f.width() * 0.85f, horizon + m * 0.08f, f.right, horizon - m * 0.02f);
        h1.lineTo(f.right, f.bottom);
        h1.close();
        c.drawPath(h1, hill);
        hill.setColor(0xFF7EC04F);
        Path h2 = new Path();
        h2.moveTo(f.left, f.bottom);
        h2.lineTo(f.left, horizon + m * 0.12f);
        h2.quadTo(f.left + f.width() * 0.55f, horizon + m * 0.02f, f.right, horizon + m * 0.16f);
        h2.lineTo(f.right, f.bottom);
        h2.close();
        c.drawPath(h2, hill);
        float tx = f.left + f.width() * 0.86f, ty = horizon - m * 0.02f;
        hill.setColor(0xFF8A5A33);
        c.drawRoundRect(new RectF(tx - m * 0.025f, ty - m * 0.18f, tx + m * 0.025f, ty + m * 0.03f), m * 0.02f, m * 0.02f, hill);
        hill.setColor(0xFF4E9A3A);
        c.drawCircle(tx, ty - m * 0.25f, m * 0.11f, hill);
        c.drawCircle(tx - m * 0.09f, ty - m * 0.18f, m * 0.08f, hill);
        c.drawCircle(tx + m * 0.09f, ty - m * 0.19f, m * 0.085f, hill);
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        RectF area = s.split ? r : new RectF(r.left, r.top, r.right, r.top + r.height() * 0.74f);
        layoutStandard(layout, area, s, main, small, date, 0.66f);
        float sw = layout.timeCap * 0.12f;
        outline.setTextSize(main.getTextSize());
        outline.setStrokeWidth(sw);
        outline.setColor(0xFFFFFFFF);
        outline.setShadowLayer(sw * 0.6f, 0, sw * 0.4f, 0x552B4C7E);
        c.drawText(layout.time, layout.left, layout.baseline, outline);
        outline.clearShadowLayer();
        main.setShader(new LinearGradient(0, layout.baseline - layout.timeCap, 0, layout.baseline,
                BLUE, 0xFF4A90D9, Shader.TileMode.CLAMP));
        small.setColor(NAVY);
        date.setColor(NAVY);
        // date on a sandy pill so it reads over the clouds
        if (layout.date != null) {
            float dw = date.measureText(layout.date);
            float dh = date.getTextSize();
            hill.setColor(SAND);
            c.drawRoundRect(new RectF(layout.centerX - dw / 2f - dh * 0.8f, layout.dateBaseline - dh * 1.05f,
                    layout.centerX + dw / 2f + dh * 0.8f, layout.dateBaseline + dh * 0.45f), dh, dh, hill);
        }
        layout.draw(c, main, small, date);
        outline.setStrokeWidth(sw * 0.35f);
        outline.setColor(NAVY);
        c.drawText(layout.time, layout.left, layout.baseline, outline);
    }
}
