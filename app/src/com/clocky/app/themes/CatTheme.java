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

/** A cat on the windowsill watching the moon, swishing its tail and blinking now and then. */
public class CatTheme extends ClockTheme {

    private static final int WARM = 0xFFFFE2B0;

    private final Paint sky = new Paint();
    private final Paint moon = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cat = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint eye = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint star = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TimeLayout layout = new TimeLayout();

    public CatTheme() {
        main.setTypeface(font("sans-serif-light", Typeface.NORMAL));
        main.setFontFeatureSettings("tnum");
        small.setTypeface(font("sans-serif-light", Typeface.NORMAL));
        date.setTypeface(font("sans-serif", Typeface.NORMAL));
        date.setLetterSpacing(0.15f);
        cat.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override public String id() { return "cat"; }
    @Override public String name() { return "Cat"; }
    @Override public boolean animated(ClockState s) { return true; }
    @Override protected int auxColor(ClockState s) { return WARM; }

    @Override
    public void drawBackground(Canvas c, RectF f, ClockState s) {
        sky.setShader(new LinearGradient(0, f.top, 0, f.bottom, 0xFF0C1230, 0xFF2B2350, Shader.TileMode.CLAMP));
        c.drawRect(f, sky);
        float m = Math.min(f.width(), f.height());
        float t = s.anim / 1000f;
        for (int i = 0; i < 80; i++) {
            float tw = 0.5f + 0.5f * (float) Math.sin(t * (0.5f + rand(i * 3)) + i);
            star.setColor(withAlpha(0xFFFFFFFF, (int) (40 + 140 * tw)));
            c.drawCircle(f.left + rand(i * 3 + 1) * f.width(), f.top + rand(i * 3 + 2) * f.height() * 0.75f,
                    Math.max(1f, m * 0.0022f * (0.4f + rand(i))), star);
        }
        // moon: top-left above the cat in landscape, low on the right in portrait,
        // and left out when folded so it never sits behind the time
        if (!s.split) drawMoon(c, f, m);

        // window sill across the bottom
        float sy = f.bottom - f.height() * 0.1f;
        sill.setShader(new LinearGradient(0, sy, 0, f.bottom, 0xFF3D2A1E, 0xFF1C120B, Shader.TileMode.CLAMP));
        c.drawRect(f.left, sy, f.right, f.bottom, sill);
        sill.setShader(null);

        drawCat(c, f.left + f.width() * 0.2f, sy, m * 0.36f, t);
    }

    private void drawMoon(Canvas c, RectF f, float m) {
        boolean landscape = f.width() >= f.height();
        float mx = f.left + f.width() * (landscape ? 0.14f : 0.78f);
        float my = f.top + f.height() * (landscape ? 0.2f : 0.7f);
        float mr = m * 0.08f;
        moon.setShader(new RadialGradient(mx, my, mr * 3, 0x44FFF2C8, 0x00FFF2C8, Shader.TileMode.CLAMP));
        c.drawCircle(mx, my, mr * 3, moon);
        moon.setShader(null);
        moon.setColor(0xFFFFF4D6);
        c.drawCircle(mx, my, mr, moon);
        moon.setColor(0x22B0A080);
        c.drawCircle(mx - mr * 0.3f, my - mr * 0.2f, mr * 0.22f, moon);
        c.drawCircle(mx + mr * 0.35f, my + mr * 0.3f, mr * 0.14f, moon);
    }

    /** Sitting cat seen from behind-ish, looking up at the moon. */
    private void drawCat(Canvas c, float x, float base, float h, float t) {
        cat.setColor(0xFF06070D);
        cat.setStyle(Paint.Style.FILL);
        // tail: a thick curve swishing along the sill
        float swish = (float) Math.sin(t * 1.3) * 0.5f + (float) Math.sin(t * 0.7) * 0.3f;
        Path tail = new Path();
        tail.moveTo(x + h * 0.25f, base - h * 0.05f);
        tail.cubicTo(x + h * 0.6f, base, x + h * (0.75f + swish * 0.1f), base - h * (0.1f + swish * 0.15f),
                x + h * (0.7f + swish * 0.2f), base - h * (0.35f + swish * 0.15f));
        cat.setStyle(Paint.Style.STROKE);
        cat.setStrokeWidth(h * 0.08f);
        c.drawPath(tail, cat);
        cat.setStyle(Paint.Style.FILL);
        // body and head
        c.drawOval(new RectF(x - h * 0.3f, base - h * 0.62f, x + h * 0.3f, base + h * 0.02f), cat);
        float hx = x + h * 0.02f, hy = base - h * 0.7f, hr = h * 0.17f;
        c.drawCircle(hx, hy, hr, cat);
        Path ears = new Path();
        ears.moveTo(hx - hr * 0.95f, hy - hr * 0.1f);
        ears.lineTo(hx - hr * 0.75f, hy - hr * 1.45f);
        ears.lineTo(hx - hr * 0.1f, hy - hr * 0.8f);
        ears.close();
        ears.moveTo(hx + hr * 0.95f, hy - hr * 0.1f);
        ears.lineTo(hx + hr * 0.8f, hy - hr * 1.45f);
        ears.lineTo(hx + hr * 0.1f, hy - hr * 0.8f);
        ears.close();
        c.drawPath(ears, cat);
        // glowing eyes that blink every ~6 seconds
        float phase = t % 6f;
        float open = phase < 0.15f ? Math.abs(phase - 0.075f) / 0.075f : 1f;
        eye.setColor(0xFFD7F25A);
        eye.setShadowLayer(hr * 0.25f, 0, 0, 0xFFD7F25A);
        float ew = hr * 0.22f, eh = hr * 0.16f * Math.max(0.08f, open);
        c.drawOval(new RectF(hx - hr * 0.5f - ew, hy - eh, hx - hr * 0.5f + ew, hy + eh), eye);
        c.drawOval(new RectF(hx + hr * 0.5f - ew, hy - eh, hx + hr * 0.5f + ew, hy + eh), eye);
        eye.clearShadowLayer();
        if (open > 0.5f) {
            eye.setColor(0xFF06070D);
            c.drawOval(new RectF(hx - hr * 0.5f - ew * 0.25f, hy - eh, hx - hr * 0.5f + ew * 0.25f, hy + eh), eye);
            c.drawOval(new RectF(hx + hr * 0.5f - ew * 0.25f, hy - eh, hx + hr * 0.5f + ew * 0.25f, hy + eh), eye);
        }
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        RectF area = new RectF(r.left + r.width() * 0.3f, r.top, r.right - r.width() * 0.04f, r.bottom - r.height() * 0.12f);
        if (s.split || r.width() < r.height()) area = new RectF(r.left, r.top, r.right, r.top + r.height() * 0.6f);
        layoutStandard(layout, area, s, main, small, date, 0.62f);
        main.setColor(WARM);
        main.setShadowLayer(layout.timeCap * 0.08f, 0, 0, 0x88FFB060);
        small.setColor(withAlpha(WARM, 180));
        date.setColor(withAlpha(WARM, 200));
        layout.draw(c, main, small, date);
    }
}
