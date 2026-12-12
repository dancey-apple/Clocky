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

/** A crackling fireplace: brick hearth, flickering flames, rising embers and warm glow. */
public class CozyFireTheme extends ClockTheme {

    private static final int CREAM = 0xFFFFE7C2;

    private final Paint brick = new Paint();
    private final Paint hearth = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint flame = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint log = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ember = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glow = new Paint();
    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TimeLayout layout = new TimeLayout();

    public CozyFireTheme() {
        main.setTypeface(font("serif", Typeface.NORMAL));
        main.setFontFeatureSettings("lnum");
        small.setTypeface(font("serif", Typeface.NORMAL));
        date.setTypeface(font("serif", Typeface.ITALIC));
        date.setLetterSpacing(0.05f);
    }

    @Override public String id() { return "fire"; }
    @Override public String name() { return "Cozy Fire"; }
    @Override public boolean animated(ClockState s) { return true; }
    @Override protected int auxColor(ClockState s) { return CREAM; }
    @Override protected Typeface auxTypeface() { return font("serif", Typeface.NORMAL); }

    /** The firebox, centred low on the screen (in the lower half when folded). */
    private RectF firebox(RectF f, boolean split) {
        float m = Math.min(f.width(), f.height());
        float w = Math.min(f.width() * 0.7f, m * 1.25f);
        float h = split ? f.height() * 0.38f : f.height() * 0.42f;
        float bottom = f.bottom - f.height() * 0.06f;
        return new RectF(f.centerX() - w / 2f, bottom - h, f.centerX() + w / 2f, bottom);
    }

    @Override
    public void drawBackground(Canvas c, RectF f, ClockState s) {
        float m = Math.min(f.width(), f.height());
        float t = s.anim / 1000f;
        // brick wall
        c.drawColor(0xFF1A0D08);
        float bh = m * 0.06f, bw = bh * 2.3f;
        int row = 0;
        for (float y = f.top; y < f.bottom; y += bh, row++) {
            float off = (row % 2) * bw / 2f;
            int col = 0;
            for (float x = f.left - off; x < f.right; x += bw, col++) {
                brick.setColor(blend(0xFF4A1E12, 0xFF6B2C17, rand(row * 97 + col)));
                c.drawRect(x + 2, y + 2, x + bw - 2, y + bh - 2, brick);
            }
        }
        RectF fb = firebox(f, s.split);
        // pulsing warm light spilling into the room
        float flick = 0.85f + 0.1f * (float) Math.sin(t * 7) + 0.05f * (float) Math.sin(t * 17);
        glow.setShader(new RadialGradient(fb.centerX(), fb.bottom - fb.height() * 0.3f,
                Math.max(f.width(), f.height()) * 0.75f * flick,
                0x66FF7A1A, 0xE6000000, Shader.TileMode.CLAMP));
        c.drawRect(f, glow);

        // stone surround and dark firebox
        float rim = m * 0.05f;
        hearth.setColor(0xFF2A2422);
        c.drawRoundRect(new RectF(fb.left - rim, fb.top - rim, fb.right + rim, fb.bottom + rim * 0.4f),
                rim * 0.5f, rim * 0.5f, hearth);
        Path arch = new Path();
        arch.moveTo(fb.left, fb.bottom);
        arch.lineTo(fb.left, fb.top + fb.height() * 0.3f);
        arch.quadTo(fb.centerX(), fb.top - fb.height() * 0.15f, fb.right, fb.top + fb.height() * 0.3f);
        arch.lineTo(fb.right, fb.bottom);
        arch.close();
        hearth.setShader(new LinearGradient(0, fb.top, 0, fb.bottom, 0xFF0A0505, 0xFF2A0E05, Shader.TileMode.CLAMP));
        c.drawPath(arch, hearth);
        hearth.setShader(null);

        c.save();
        c.clipPath(arch);
        // flames: layered tongues, back (red) to front (yellow-white)
        float base = fb.bottom - fb.height() * 0.16f;
        int[][] layers = {{0xFFB3200A, 0xFFFF5A0A}, {0xFFFF6A00, 0xFFFFA22E}, {0xFFFFB13B, 0xFFFFF1B8}};
        for (int L = 0; L < 3; L++) {
            float hMax = fb.height() * (0.78f - L * 0.18f);
            int tongues = 7 - L;
            for (int i = 0; i < tongues; i++) {
                float k = (i + 0.5f) / tongues;
                float x = fb.left + fb.width() * (0.18f + 0.64f * k);
                float centre = 1f - Math.abs(k - 0.5f) * 1.4f;
                float ph = t * (5f + L) + i * 1.9f + L;
                float h = hMax * centre * (0.75f + 0.25f * (float) Math.sin(ph) + 0.1f * (float) Math.sin(ph * 2.7f));
                float w = fb.width() * (0.12f - L * 0.025f);
                float sway = (float) Math.sin(ph * 0.7f) * w * 0.35f;
                Path p = new Path();
                p.moveTo(x - w, base);
                p.cubicTo(x - w, base - h * 0.45f, x - w * 0.2f + sway, base - h * 0.75f, x + sway * 1.5f, base - h);
                p.cubicTo(x + w * 0.2f + sway, base - h * 0.75f, x + w, base - h * 0.45f, x + w, base);
                p.close();
                flame.setShader(new LinearGradient(0, base, 0, base - h, layers[L][1], withAlpha(layers[L][0], 0),
                        Shader.TileMode.CLAMP));
                c.drawPath(p, flame);
            }
        }
        c.restore();

        // logs and glowing coals
        float lh = fb.height() * 0.1f;
        log.setColor(0xFF3B2314);
        c.save();
        c.rotate(-6, fb.centerX(), base);
        c.drawRoundRect(new RectF(fb.left + fb.width() * 0.12f, base - lh * 0.4f, fb.right - fb.width() * 0.25f,
                base + lh * 0.6f), lh / 2f, lh / 2f, log);
        c.restore();
        c.save();
        c.rotate(7, fb.centerX(), base);
        c.drawRoundRect(new RectF(fb.left + fb.width() * 0.28f, base - lh * 0.2f, fb.right - fb.width() * 0.1f,
                base + lh * 0.8f), lh / 2f, lh / 2f, log);
        c.restore();
        for (int i = 0; i < 16; i++) {
            float x = fb.left + fb.width() * (0.15f + 0.7f * rand(i * 3));
            float a = 0.5f + 0.5f * (float) Math.sin(t * 3 + i * 2.3);
            ember.setColor(blend(0xFF7A1A05, 0xFFFFB13B, a));
            c.drawCircle(x, fb.bottom - fb.height() * 0.07f, fb.width() * 0.012f, ember);
        }
        // grate bars
        hearth.setColor(0xFF111111);
        for (int i = 0; i < 6; i++) {
            float x = fb.left + fb.width() * (0.15f + 0.14f * i);
            c.drawRect(x, fb.bottom - fb.height() * 0.12f, x + m * 0.008f, fb.bottom, hearth);
        }

        // embers drifting up from the fire
        for (int i = 0; i < 30; i++) {
            float life = (rand(i * 5) + t * (0.12f + 0.1f * rand(i * 5 + 1))) % 1f;
            float x = fb.left + fb.width() * (0.25f + 0.5f * rand(i * 5 + 2))
                    + (float) Math.sin(t * 2 + i) * m * 0.02f * life;
            float y = base - life * (base - f.top) * 0.9f;
            ember.setColor(withAlpha(0xFFFFA040, (int) (255 * (1 - life))));
            ember.setShadowLayer(m * 0.006f, 0, 0, 0xFFFF6A00);
            c.drawCircle(x, y, Math.max(1.2f, m * 0.003f), ember);
        }
        ember.clearShadowLayer();
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        // above the fireplace mantel
        RectF fb = firebox(r, s.split);
        RectF area = s.split ? r : new RectF(r.left, r.top, r.right, fb.top - Math.min(r.width(), r.height()) * 0.07f);
        layoutStandard(layout, area, s, main, small, date, 0.78f);
        main.setColor(CREAM);
        main.setShadowLayer(layout.timeCap * 0.12f, 0, 0, 0xCCFF7A1A);
        small.setColor(0xFFFFB866);
        date.setColor(0xFFFFD9A8);
        date.setShadowLayer(layout.timeCap * 0.05f, 0, 0, 0xFF000000);
        layout.draw(c, main, small, date);
    }
}
