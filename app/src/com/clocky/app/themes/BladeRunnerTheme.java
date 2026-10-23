package com.clocky.app.themes;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import com.clocky.app.ClockState;

/** Rainy neon-noir city skyline with flickering amber digits and scanlines. */
public class BladeRunnerTheme extends ClockTheme {

    private static final int AMBER = 0xFFFF9A3C;
    private static final int TEAL = 0xFF4FD6E0;
    private static final int DROPS = 160;
    private static final int BUILDINGS = 34;

    private final Paint sky = new Paint();
    private final Paint haze = new Paint();
    private final Paint city = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint window = new Paint();
    private final Paint rain = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint scan = new Paint();
    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tag = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TimeLayout layout = new TimeLayout();

    public BladeRunnerTheme() {
        Typeface thin = font("sans-serif-condensed-light", Typeface.NORMAL);
        main.setTypeface(thin);
        main.setFontFeatureSettings("tnum");
        main.setLetterSpacing(0.04f);
        small.setTypeface(thin);
        small.setFontFeatureSettings("tnum");
        date.setTypeface(font("sans-serif-condensed", Typeface.NORMAL));
        date.setLetterSpacing(0.35f);
        tag.setTypeface(font("sans-serif-condensed", Typeface.NORMAL));
        tag.setLetterSpacing(0.4f);
        rain.setStrokeCap(Paint.Cap.ROUND);

        Bitmap lines = Bitmap.createBitmap(1, 4, Bitmap.Config.ARGB_8888);
        lines.setPixel(0, 0, 0x00000000);
        lines.setPixel(0, 1, 0x00000000);
        lines.setPixel(0, 2, 0x40000000);
        lines.setPixel(0, 3, 0x50000000);
        scan.setShader(new BitmapShader(lines, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
    }

    @Override public String id() { return "bladerunner"; }
    @Override public String name() { return "Blade Runner"; }
    @Override public boolean animated(ClockState s) { return true; }

    @Override
    protected int auxColor(ClockState s) {
        return TEAL;
    }

    @Override
    protected Typeface auxTypeface() {
        return font("sans-serif-condensed-light", Typeface.NORMAL);
    }

    @Override
    public void drawBackground(Canvas c, RectF f, ClockState s) {
        sky.setShader(new LinearGradient(0, f.top, 0, f.bottom,
                new int[]{0xFF02060B, 0xFF071722, 0xFF122633, 0xFF3A1E0C},
                new float[]{0f, 0.45f, 0.75f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(f, sky);
        haze.setShader(new RadialGradient(f.centerX(), f.bottom, f.width() * 0.7f,
                0x66FF6A00, 0x00FF6A00, Shader.TileMode.CLAMP));
        c.drawRect(f, haze);

        // skyline silhouettes with a few lit windows
        float baseY = f.bottom;
        float bw = f.width() / (BUILDINGS * 0.62f);
        float sz = Math.max(2f, Math.min(f.width(), f.height()) * 0.004f);
        for (int layer = 0; layer < 2; layer++) {
            city.setColor(layer == 0 ? 0xFF0B1A24 : 0xFF04090D);
            for (int i = 0; i < BUILDINGS; i++) {
                int seed = i * 7 + layer * 1000;
                float x = f.left + (i * 0.62f + rand(seed) * 0.4f - 0.3f) * bw + layer * bw * 0.3f;
                float w = bw * (0.5f + rand(seed + 1) * 0.6f);
                float hgt = f.height() * (layer == 0 ? 0.2f + rand(seed + 2) * 0.28f
                        : 0.08f + rand(seed + 2) * 0.2f);
                c.drawRect(x, baseY - hgt, x + w, baseY, city);
                if (layer == 1) continue;
                for (int k = 0; k < 14; k++) {
                    float r = rand(seed * 31 + k);
                    if (r > 0.55f) continue;
                    float wx = x + w * (0.1f + 0.8f * rand(seed * 17 + k));
                    float wy = baseY - hgt * (0.05f + 0.9f * rand(seed * 13 + k));
                    window.setColor(r < 0.2f ? 0x99FFB060 : (r < 0.35f ? 0x7740E0F0 : 0x55FFFFFF));
                    c.drawRect(wx, wy, wx + sz, wy + sz * 1.5f, window);
                }
            }
        }

        // a slow, distant spinner light crossing the sky
        float t = s.anim / 1000f;
        float px = f.left + ((t * 0.02f) % 1.4f - 0.2f) * f.width();
        float py = f.top + f.height() * (0.18f + 0.02f * (float) Math.sin(t * 0.5));
        boolean blink = ((int) (t * 2)) % 2 == 0;
        window.setColor(blink ? 0xFFFF3030 : 0xFFFFFFFF);
        c.drawCircle(px, py, sz * 1.2f, window);

        // rain
        float len = f.height() * 0.05f;
        rain.setStrokeWidth(Math.max(1f, sz * 0.4f));
        for (int i = 0; i < DROPS; i++) {
            float speed = 0.7f + rand(i * 3) * 0.8f;          // screen heights per second
            float y0 = rand(i * 3 + 1);
            float x0 = rand(i * 3 + 2);
            float prog = (y0 + t * speed) % 1.2f - 0.1f;
            float y = f.top + prog * f.height();
            float x = f.left + x0 * f.width() * 1.1f - prog * f.width() * 0.08f;
            rain.setColor(i % 4 == 0 ? 0x5599E0FF : 0x30B0D8E8);
            c.drawLine(x, y, x - len * 0.15f, y + len * (0.6f + speed * 0.4f), rain);
        }
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        layoutStandard(layout, r, s, main, small, date, 0.55f);
        if (layout.date != null) layout.date = layout.date.toUpperCase();

        // occasional neon flicker
        long sec = s.now / 1000;
        boolean flickerWindow = rand((int) (sec / 7)) < 0.4f && (sec % 7) == 3;
        int alpha = 255;
        if (flickerWindow) {
            int ms = s.millis;
            if ((ms > 80 && ms < 140) || (ms > 220 && ms < 260)) alpha = 90;
        }

        main.setColor(withAlpha(AMBER, alpha));
        main.setShadowLayer(layout.timeCap * 0.12f, 0, 0, withAlpha(0xFFFF6A00, alpha));
        small.setColor(withAlpha(TEAL, alpha));
        small.setShadowLayer(layout.timeCap * 0.06f, 0, 0, TEAL);
        date.setColor(TEAL);
        date.setShadowLayer(layout.timeCap * 0.05f, 0, 0, 0xFF1AA0B0);
        layout.draw(c, main, small, date);

        // tags above the time
        tag.setTextAlign(Paint.Align.LEFT);
        tag.setTextSize(Math.max(10f, layout.timeCap * 0.11f));
        tag.setColor(0xCC4FD6E0);
        float ty = layout.top - layout.timeCap * 0.2f;
        c.drawText("LOS ANGELES", layout.left, ty, tag);
        tag.setTextAlign(Paint.Align.RIGHT);
        tag.setColor(0xCCFF9A3C);
        float right = layout.left + layout.timeW;
        c.drawText("ロサンゼルス", right, ty, tag);

        // CRT scanlines over the whole clock area
        c.drawRect(r, scan);
    }
}
