package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import com.clocky.app.ClockState;

/** Underwater: shafts of sunlight, rising bubbles, swaying kelp and drifting fish. */
public class OceanTheme extends ClockTheme {

    private static final int AQUA = 0xFF7FF6FF;

    private final Paint water = new Paint();
    private final Paint ray = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bubble = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint kelp = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fish = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sand = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TimeLayout layout = new TimeLayout();

    public OceanTheme() {
        main.setTypeface(font("sans-serif-light", Typeface.NORMAL));
        main.setFontFeatureSettings("tnum");
        small.setTypeface(font("sans-serif-light", Typeface.NORMAL));
        date.setTypeface(font("sans-serif", Typeface.NORMAL));
        date.setLetterSpacing(0.2f);
        bubble.setStyle(Paint.Style.STROKE);
        kelp.setStyle(Paint.Style.STROKE);
        kelp.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override public String id() { return "ocean"; }
    @Override public String name() { return "Ocean"; }
    @Override public boolean animated(ClockState s) { return true; }
    @Override protected int auxColor(ClockState s) { return AQUA; }

    @Override
    public void drawBackground(Canvas c, RectF f, ClockState s) {
        water.setShader(new LinearGradient(0, f.top, 0, f.bottom,
                new int[]{0xFF0A8FB8, 0xFF05557F, 0xFF022640, 0xFF010F1F}, null, Shader.TileMode.CLAMP));
        c.drawRect(f, water);
        float m = Math.min(f.width(), f.height());
        float t = s.anim / 1000f;

        // god rays from the surface
        for (int i = 0; i < 6; i++) {
            float x = f.left + f.width() * (0.1f + 0.16f * i) + (float) Math.sin(t * 0.3 + i) * m * 0.05f;
            float w = m * (0.04f + 0.05f * rand(i * 3));
            float a = 0.5f + 0.5f * (float) Math.sin(t * 0.4 + i * 1.7);
            Path p = new Path();
            p.moveTo(x - w, f.top);
            p.lineTo(x + w, f.top);
            p.lineTo(x + w * 3 + f.height() * 0.25f, f.bottom * 0.85f);
            p.lineTo(x - w + f.height() * 0.25f, f.bottom * 0.85f);
            p.close();
            ray.setShader(new LinearGradient(0, f.top, 0, f.bottom * 0.85f, withAlpha(0xFFBFF6FF, (int) (40 * a)),
                    0x00BFF6FF, Shader.TileMode.CLAMP));
            c.drawPath(p, ray);
        }

        // sandy floor
        float floor = f.bottom - f.height() * 0.08f;
        sand.setColor(0xFF1A2E3A);
        Path sp = new Path();
        sp.moveTo(f.left, f.bottom);
        sp.lineTo(f.left, floor);
        sp.quadTo(f.centerX(), floor - m * 0.05f, f.right, floor + m * 0.01f);
        sp.lineTo(f.right, f.bottom);
        sp.close();
        c.drawPath(sp, sand);

        // kelp swaying
        for (int i = 0; i < 9; i++) {
            float x = f.left + f.width() * rand(i * 7 + 1);
            float h = f.height() * (0.25f + 0.3f * rand(i * 7 + 2));
            kelp.setStrokeWidth(m * (0.012f + 0.01f * rand(i * 7 + 3)));
            kelp.setColor(i % 2 == 0 ? 0xFF0F5E3A : 0xFF16774A);
            Path k = new Path();
            k.moveTo(x, f.bottom);
            int segs = 6;
            for (int j = 1; j <= segs; j++) {
                float y = f.bottom - h * j / segs;
                float sway = (float) Math.sin(t * 0.9 + i + j * 0.6) * m * 0.025f * j / segs;
                k.lineTo(x + sway, y);
            }
            c.drawPath(k, kelp);
        }

        // fish drifting across, each school at its own depth and speed
        for (int i = 0; i < 6; i++) {
            float speed = 0.02f + rand(i * 5) * 0.03f;
            boolean right = i % 2 == 0;
            float prog = (rand(i * 5 + 1) + t * speed) % 1.3f - 0.15f;
            float x = f.left + (right ? prog : 1 - prog) * f.width();
            float y = f.top + f.height() * (0.25f + 0.5f * rand(i * 5 + 2)) + (float) Math.sin(t + i) * m * 0.01f;
            float sz = m * (0.025f + 0.02f * rand(i * 5 + 3));
            int col = new int[]{0xFFFFB347, 0xFFFFE066, 0xFF7FD4FF}[i % 3];
            for (int j = 0; j < 3; j++) {
                float ox = (right ? -1 : 1) * j * sz * 2.2f, oy = (j - 1) * sz * 1.1f * (j % 2 == 0 ? 1 : -1);
                drawFish(c, x + ox, y + oy, sz, right, col);
            }
        }

        // bubbles
        bubble.setStrokeWidth(Math.max(1f, m * 0.002f));
        for (int i = 0; i < 40; i++) {
            float speed = 0.04f + rand(i * 4) * 0.08f;
            float y = 1f - (rand(i * 4 + 1) + t * speed) % 1.1f;
            float x = rand(i * 4 + 2) + 0.01f * (float) Math.sin(t * 2 + i);
            float r = m * (0.004f + 0.01f * rand(i * 4 + 3));
            bubble.setColor(0x88DDFBFF);
            c.drawCircle(f.left + x * f.width(), f.top + y * f.height(), r, bubble);
        }
    }

    private void drawFish(Canvas c, float x, float y, float sz, boolean right, int col) {
        fish.setColor(withAlpha(col, 200));
        float dir = right ? 1 : -1;
        c.drawOval(new RectF(x - sz, y - sz * 0.45f, x + sz, y + sz * 0.45f), fish);
        Path tail = new Path();
        tail.moveTo(x - dir * sz * 0.8f, y);
        tail.lineTo(x - dir * sz * 1.5f, y - sz * 0.45f);
        tail.lineTo(x - dir * sz * 1.5f, y + sz * 0.45f);
        tail.close();
        c.drawPath(tail, fish);
        fish.setColor(0xFF04121E);
        c.drawCircle(x + dir * sz * 0.55f, y - sz * 0.1f, sz * 0.1f, fish);
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        layoutStandard(layout, r, s, main, small, date, 0.6f);
        if (layout.date != null) layout.date = layout.date.toUpperCase();
        main.setShader(new LinearGradient(0, layout.baseline - layout.timeCap, 0, layout.baseline,
                0xFFFFFFFF, AQUA, Shader.TileMode.CLAMP));
        main.setShadowLayer(layout.timeCap * 0.1f, 0, 0, 0xFF00B8D9);
        small.setColor(AQUA);
        date.setColor(0xFFCFF9FF);
        date.setShadowLayer(layout.timeCap * 0.05f, 0, 0, 0xFF003A55);
        // gentle bob, like looking through water
        float bob = (float) Math.sin(s.anim / 1000f * 0.8f) * layout.timeCap * 0.02f;
        c.save();
        c.translate(0, bob);
        layout.draw(c, main, small, date);
        c.restore();
    }
}
