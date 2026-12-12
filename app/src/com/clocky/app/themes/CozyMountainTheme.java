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

/**
 * Snowy mountains and a cabin with a warm window and chimney smoke. The sky follows
 * the real time of day: dawn, daylight, sunset and a starry night.
 */
public class CozyMountainTheme extends ClockTheme {

    private final Paint sky = new Paint();
    private final Paint orb = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint star = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mtn = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tree = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cabin = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint smoke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint snow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TimeLayout layout = new TimeLayout();

    public CozyMountainTheme() {
        main.setTypeface(font("sans-serif-light", Typeface.NORMAL));
        main.setFontFeatureSettings("tnum");
        small.setTypeface(font("sans-serif-light", Typeface.NORMAL));
        date.setTypeface(font("sans-serif", Typeface.NORMAL));
        date.setLetterSpacing(0.18f);
    }

    @Override public String id() { return "mountain"; }
    @Override public String name() { return "Cozy Mountain"; }
    @Override public boolean animated(ClockState s) { return true; }
    @Override protected int auxColor(ClockState s) { return 0xFFFFF6E8; }

    /** 0 = deep night, 1 = full day, using the hour of day. */
    private static float daylight(ClockState s) {
        float h = s.hour24 + s.minute / 60f;
        if (h < 5 || h >= 21) return 0f;
        if (h < 8) return (h - 5) / 3f;
        if (h < 17) return 1f;
        return 1f - (h - 17) / 4f;
    }

    /** 1 around sunrise and sunset, for the orange glow. */
    private static float golden(ClockState s) {
        float h = s.hour24 + s.minute / 60f;
        float a = 1f - Math.min(1f, Math.abs(h - 6.5f) / 1.5f);
        float b = 1f - Math.min(1f, Math.abs(h - 18.5f) / 1.5f);
        return Math.max(0f, Math.max(a, b));
    }

    @Override
    public void drawBackground(Canvas c, RectF f, ClockState s) {
        float d = daylight(s), g = golden(s);
        float m = Math.min(f.width(), f.height());
        float t = s.anim / 1000f;
        int top = blend(blend(0xFF050A1F, 0xFF3C8FD8, d), 0xFF3A2C6B, g * 0.6f);
        int bottom = blend(blend(0xFF1B2347, 0xFFBFE4FF, d), 0xFFFF9E5E, g);
        sky.setShader(new LinearGradient(0, f.top, 0, f.bottom * 0.75f, top, bottom, Shader.TileMode.CLAMP));
        c.drawRect(f, sky);

        // stars fade out with daylight
        if (d < 0.6f) {
            for (int i = 0; i < 120; i++) {
                float tw = 0.5f + 0.5f * (float) Math.sin(t * (0.6f + rand(i * 3)) + i);
                star.setColor(withAlpha(0xFFFFFFFF, (int) ((1 - d / 0.6f) * (50 + 150 * tw))));
                c.drawCircle(f.left + rand(i * 3 + 1) * f.width(), f.top + rand(i * 3 + 2) * f.height() * 0.6f,
                        Math.max(1f, m * 0.0022f * (0.4f + rand(i))), star);
            }
        }
        // sun by day, moon by night
        // low over the far peaks, below the time; skipped when folded (the time fills the sky)
        float ox = f.left + f.width() * 0.9f, oy = f.top + f.height() * (0.56f + 0.06f * (1 - d));
        if (s.split) {
            // no sun or moon
        } else if (d > 0.3f) {
            orb.setShader(new RadialGradient(ox, oy, m * 0.25f, withAlpha(blend(0xFFFFF3B0, 0xFFFF9E5E, g), 120),
                    0x00FFFFFF, Shader.TileMode.CLAMP));
            c.drawCircle(ox, oy, m * 0.25f, orb);
            orb.setShader(null);
            orb.setColor(blend(0xFFFFF7D6, 0xFFFFC27A, g));
            c.drawCircle(ox, oy, m * 0.06f, orb);
        } else {
            orb.setShader(null);
            orb.setColor(0xFFF2F0E6);
            c.drawCircle(ox, oy, m * 0.05f, orb);
            orb.setColor(top);
            c.drawCircle(ox + m * 0.022f, oy - m * 0.012f, m * 0.045f, orb);
        }

        // three mountain ranges, far to near, with snow caps on the far ones
        int[] cols = {blend(0xFF2A3560, 0xFF8FA7C9, d), blend(0xFF1E2747, 0xFF5D7799, d), blend(0xFF121A30, 0xFF3D5470, d)};
        float[] heights = {0.5f, 0.38f, 0.26f};
        for (int L = 0; L < 3; L++) {
            float baseY = f.bottom - f.height() * 0.12f * L;
            Path p = new Path();
            p.moveTo(f.left, f.bottom);
            int peaks = 5 + L;
            float prevX = f.left, prevY = baseY - f.height() * heights[L] * 0.5f;
            p.lineTo(prevX, prevY);
            Path caps = new Path();
            for (int i = 0; i <= peaks * 2; i++) {
                float x = f.left + f.width() * i / (peaks * 2f);
                boolean peak = i % 2 == 1;
                float h = f.height() * heights[L] * (peak ? 0.75f + 0.35f * rand(L * 50 + i) : 0.3f + 0.2f * rand(L * 50 + i));
                float y = baseY - h;
                p.lineTo(x, y);
                if (peak && L < 2) {
                    float cap = f.height() * 0.05f;
                    float dxL = (x - prevX) * cap / Math.max(1f, prevY - y);
                    caps.moveTo(x, y);
                    caps.lineTo(x - dxL, y + cap);
                    caps.lineTo(x - dxL * 0.3f, y + cap * 0.7f);
                    caps.lineTo(x + dxL * 0.4f, y + cap * 1.05f);
                    caps.lineTo(x + dxL, y + cap * 0.9f);
                    caps.close();
                }
                prevX = x;
                prevY = y;
            }
            p.lineTo(f.right, f.bottom);
            p.close();
            mtn.setColor(cols[L]);
            c.drawPath(p, mtn);
            mtn.setColor(blend(0xFFB7C4DB, 0xFFFFFFFF, d));
            c.drawPath(caps, mtn);
        }

        // snowy foreground with pines and the cabin
        float ground = f.bottom - f.height() * 0.1f;
        snow.setColor(blend(0xFF8C9BB8, 0xFFF4F8FF, d));
        Path gp = new Path();
        gp.moveTo(f.left, f.bottom);
        gp.lineTo(f.left, ground);
        gp.quadTo(f.centerX(), ground - m * 0.05f, f.right, ground + m * 0.01f);
        gp.lineTo(f.right, f.bottom);
        gp.close();
        c.drawPath(gp, snow);
        tree.setColor(blend(0xFF0A1A14, 0xFF1F4A33, d));
        for (int i = 0; i < 9; i++) {
            float x = f.left + f.width() * (i < 5 ? 0.02f + i * 0.05f : 0.72f + (i - 5) * 0.07f);
            float h = m * (0.14f + 0.1f * rand(i * 13));
            drawPine(c, x, ground + m * 0.01f, h);
        }

        float cx = f.left + f.width() * 0.5f, cw = m * 0.2f, ch = m * 0.12f, cb = ground - m * 0.005f;
        cabin.setColor(blend(0xFF2A160B, 0xFF6B3E22, d));
        c.drawRect(cx - cw / 2f, cb - ch, cx + cw / 2f, cb, cabin);
        // chimney
        c.drawRect(cx + cw * 0.22f, cb - ch - m * 0.08f, cx + cw * 0.34f, cb - ch, cabin);
        // snowy roof
        Path roof = new Path();
        roof.moveTo(cx - cw * 0.65f, cb - ch + m * 0.005f);
        roof.lineTo(cx, cb - ch - m * 0.09f);
        roof.lineTo(cx + cw * 0.65f, cb - ch + m * 0.005f);
        roof.close();
        cabin.setColor(blend(0xFFC9D3E6, 0xFFFFFFFF, d));
        c.drawPath(roof, cabin);
        // glowing windows and door
        float glowA = 1f - d * 0.6f;
        cabin.setColor(blend(0xFF6B3E22, 0xFFFFC566, glowA));
        cabin.setShadowLayer(m * 0.03f * glowA, 0, 0, 0xFFFFA030);
        float ww = cw * 0.2f;
        c.drawRect(cx - cw * 0.38f, cb - ch * 0.7f, cx - cw * 0.38f + ww, cb - ch * 0.7f + ww, cabin);
        c.drawRect(cx + cw * 0.18f, cb - ch * 0.7f, cx + cw * 0.18f + ww, cb - ch * 0.7f + ww, cabin);
        cabin.clearShadowLayer();
        cabin.setColor(0xFF2A160B);
        c.drawRect(cx - cw * 0.08f, cb - ch * 0.6f, cx + cw * 0.08f, cb, cabin);

        // chimney smoke puffs curling upward
        float sx = cx + cw * 0.28f, sy = cb - ch - m * 0.08f;
        for (int i = 0; i < 10; i++) {
            float life = (t * 0.12f + i / 10f) % 1f;
            float x = sx + life * m * 0.15f + (float) Math.sin(t + i * 1.3) * m * 0.015f * life;
            float y = sy - life * m * 0.35f;
            smoke.setColor(withAlpha(blend(0xFF8890A0, 0xFFFFFFFF, d), (int) (110 * (1 - life))));
            c.drawCircle(x, y, m * (0.012f + 0.03f * life), smoke);
        }

        // light snowfall
        for (int i = 0; i < 90; i++) {
            float y = (rand(i * 4 + 1) + t * (0.02f + 0.04f * rand(i * 4))) % 1.05f;
            float x = rand(i * 4 + 2) + 0.015f * (float) Math.sin(t * 0.7 + i);
            snow.setColor(withAlpha(0xFFFFFFFF, (int) (100 + 120 * rand(i * 4 + 3))));
            c.drawCircle(f.left + x * f.width(), f.top + y * f.height(), Math.max(1.2f, m * 0.0035f * (0.5f + rand(i * 4 + 3))), snow);
        }
    }

    private void drawPine(Canvas c, float x, float base, float h) {
        Path p = new Path();
        for (int i = 0; i < 3; i++) {
            float top = base - h * (1f - i * 0.25f);
            float bot = base - h * (0.55f - i * 0.25f);
            float half = h * (0.18f + i * 0.07f);
            p.moveTo(x, top);
            p.lineTo(x + half, bot);
            p.lineTo(x - half, bot);
            p.close();
        }
        c.drawPath(p, tree);
        c.drawRect(x - h * 0.03f, base - h * 0.08f, x + h * 0.03f, base, tree);
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        float d = daylight(s);
        RectF area = s.split ? r : new RectF(r.left, r.top, r.right, r.top + r.height() * 0.55f);
        layoutStandard(layout, area, s, main, small, date, 0.72f);
        if (layout.date != null) layout.date = layout.date.toUpperCase();
        main.setColor(0xFFFFFFFF);
        main.setShadowLayer(layout.timeCap * 0.08f, 0, layout.timeCap * 0.02f, withAlpha(0xFF0A1430, (int) (120 + 100 * d)));
        small.setColor(0xFFFFF0DA);
        small.setShadowLayer(layout.timeCap * 0.05f, 0, 0, 0x88000000);
        date.setColor(0xFFFFF0DA);
        date.setShadowLayer(layout.timeCap * 0.05f, 0, 0, 0xAA000000);
        layout.draw(c, main, small, date);
    }
}
