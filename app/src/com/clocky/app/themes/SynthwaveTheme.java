package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import com.clocky.app.ClockState;

/** 80s outrun: striped sunset, neon grid racing towards you, chrome lettering. */
public class SynthwaveTheme extends ClockTheme {

    private static final int PINK = 0xFFFF2BD6;
    private static final int CYAN = 0xFF00F0FF;

    private final Paint sky = new Paint();
    private final Paint sun = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glow = new Paint();
    private final Paint ground = new Paint();
    private final Paint grid = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mountain = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint star = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TimeLayout layout = new TimeLayout();

    public SynthwaveTheme() {
        Typeface ital = font("sans-serif-black", Typeface.ITALIC);
        main.setTypeface(ital);
        main.setFontFeatureSettings("tnum");
        small.setTypeface(ital);
        small.setFontFeatureSettings("tnum");
        date.setTypeface(font("sans-serif-medium", Typeface.ITALIC));
        date.setLetterSpacing(0.3f);
        grid.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override public String id() { return "synthwave"; }
    @Override public String name() { return "Synthwave"; }
    @Override public boolean animated(ClockState s) { return true; }

    @Override
    protected int auxColor(ClockState s) {
        return CYAN;
    }

    @Override
    protected Typeface auxTypeface() {
        return font("sans-serif-medium", Typeface.ITALIC);
    }

    @Override
    public void drawBackground(Canvas c, RectF f, ClockState s) {
        // when split, the horizon sits on the fold so the grid fills the lower screen
        float horizon = f.top + f.height() * (s.split ? 0.5f : 0.64f);
        float t = s.anim / 1000f;

        sky.setShader(new LinearGradient(0, f.top, 0, horizon,
                new int[]{0xFF07011A, 0xFF22074A, 0xFF6A1478, 0xFFC2267A},
                new float[]{0f, 0.45f, 0.82f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(f.left, f.top, f.right, horizon, sky);

        for (int i = 0; i < 90; i++) {
            float y = f.top + rand(i * 3 + 1) * (horizon - f.top) * 0.7f;
            float a = 0.4f + 0.6f * (0.5f + 0.5f * (float) Math.sin(t * 1.3f + i));
            star.setColor(withAlpha(0xFFFFFFFF, (int) (160 * a)));
            c.drawCircle(f.left + rand(i * 3) * f.width(), y,
                    Math.max(1f, f.width() * 0.0012f * (0.5f + rand(i * 3 + 2))), star);
        }

        // sun with stripes cut out (stripes repaint the sky shader)
        float sr = Math.min(f.width(), f.height()) * (s.split ? 0.2f : 0.26f);
        float scx = f.centerX(), scy = horizon - sr * 0.35f;
        glow.setShader(new RadialGradient(scx, scy, sr * 2.2f, 0x66FF2BD6, 0x00FF2BD6,
                Shader.TileMode.CLAMP));
        c.drawCircle(scx, scy, sr * 2.2f, glow);
        sun.setShader(new LinearGradient(0, scy - sr, 0, scy + sr,
                new int[]{0xFFFFF27A, 0xFFFFB13B, 0xFFFF4F7B, 0xFFE0218A},
                new float[]{0f, 0.35f, 0.7f, 1f}, Shader.TileMode.CLAMP));
        c.save();
        c.clipRect(f.left, f.top, f.right, horizon);
        c.drawCircle(scx, scy, sr, sun);
        float scroll = (t * 0.25f) % 1f;
        for (int i = 0; i < 9; i++) {
            float k = (i + scroll) / 9f;                   // 0 at middle of sun, 1 at bottom
            float y = scy + sr * 0.05f + k * sr;
            float th = sr * (0.015f + 0.075f * k);
            c.drawRect(scx - sr - 2, y, scx + sr + 2, y + th, sky);
        }
        c.restore();

        // distant mountains
        mountain.setShader(new LinearGradient(0, horizon - sr * 0.6f, 0, horizon,
                0xFF1A0533, 0xFF3A0A5A, Shader.TileMode.CLAMP));
        android.graphics.Path m = new android.graphics.Path();
        m.moveTo(f.left, horizon);
        int peaks = 14;
        for (int i = 0; i <= peaks; i++) {
            float x = f.left + f.width() * i / peaks;
            boolean centre = Math.abs(x - scx) < sr * 1.1f;
            float hgt = centre ? sr * 0.05f : sr * (0.15f + rand(i * 19) * 0.45f);
            m.lineTo(x, horizon - hgt);
        }
        m.lineTo(f.right, horizon);
        m.close();
        c.drawPath(m, mountain);

        // ground
        ground.setShader(new LinearGradient(0, horizon, 0, f.bottom, 0xFF1A0436, 0xFF050010,
                Shader.TileMode.CLAMP));
        c.drawRect(f.left, horizon, f.right, f.bottom, ground);

        float depth = f.bottom - horizon;
        float sw = Math.max(1.5f, f.width() * 0.0022f);
        grid.setStrokeWidth(sw);
        grid.setShadowLayer(sw * 3, 0, 0, PINK);
        // horizontal lines rushing towards the viewer
        float phase = (t * 0.9f) % 1f;
        for (int i = 0; i < 18; i++) {
            float z = i + 1 - phase;            // distance
            float y = horizon + depth / z;
            if (y > f.bottom) continue;
            float fade = Math.min(1f, (y - horizon) / (depth * 0.25f));
            grid.setColor(withAlpha(PINK, (int) (60 + 195 * fade)));
            c.drawLine(f.left, y, f.right, y, grid);
        }
        // vertical lines converging on the vanishing point
        int lines = 22;
        float spread = f.width() * 2.8f;
        for (int i = -lines; i <= lines; i++) {
            float xb = scx + spread * i / lines;
            float xt = scx + (xb - scx) * 0.04f;
            grid.setColor(withAlpha(PINK, 200));
            c.drawLine(xt, horizon, xb, f.bottom, grid);
        }
        grid.clearShadowLayer();
        // horizon glow line
        grid.setColor(0xFFFF8AE8);
        grid.setStrokeWidth(sw * 1.5f);
        c.drawLine(f.left, horizon, f.right, horizon, grid);
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        // keep the time in the sky, above the sun
        RectF area = s.split ? r : new RectF(r.left, r.top, r.right, r.top + r.height() * 0.62f);
        layoutStandard(layout, area, s, main, small, date, s.split ? 0.6f : 0.7f);
        if (layout.date != null) layout.date = layout.date.toUpperCase();

        float top = layout.baseline - layout.timeCap;
        main.setShader(new LinearGradient(0, top, 0, layout.baseline,
                new int[]{0xFF7DF9FF, 0xFFFFFFFF, 0xFFB3E5FF, 0xFF4A1A7A, 0xFFFF6AD5, 0xFFFFD1F5},
                new float[]{0f, 0.35f, 0.5f, 0.52f, 0.75f, 1f}, Shader.TileMode.CLAMP));
        main.setShadowLayer(layout.timeCap * 0.1f, 0, 0, PINK);
        small.setColor(CYAN);
        small.setShadowLayer(layout.timeCap * 0.06f, 0, 0, CYAN);
        date.setColor(CYAN);
        date.setShadowLayer(layout.timeCap * 0.05f, 0, 0, 0xFF0090FF);
        layout.draw(c, main, small, date);
    }
}
