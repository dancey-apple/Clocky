package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import com.clocky.app.ClockState;

/** Space-ranger wrist communicator: white armour, purple trim, lime-green LCD. */
public class BuzzTheme extends ClockTheme {

    private static final int LIME = 0xFF9BFF2E;
    private static final int PURPLE = 0xFF6A2FB8;

    private final Paint bg = new Paint();
    private final Paint star = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint plate = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint screen = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint btn = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TimeLayout layout = new TimeLayout();

    public BuzzTheme() {
        Typeface t = font("sans-serif-condensed", Typeface.BOLD);
        main.setTypeface(font("monospace", Typeface.BOLD));
        small.setTypeface(font("monospace", Typeface.BOLD));
        date.setTypeface(t);
        date.setLetterSpacing(0.2f);
        label.setTypeface(t);
        label.setLetterSpacing(0.25f);
        label.setTextAlign(Paint.Align.CENTER);
    }

    @Override public String id() { return "buzz"; }
    @Override public String name() { return "Buzz Lightyear"; }
    @Override public boolean animated(ClockState s) { return true; }
    @Override protected int auxColor(ClockState s) { return LIME; }
    @Override protected Typeface auxTypeface() { return font("sans-serif-condensed", Typeface.BOLD); }

    @Override
    public void drawBackground(Canvas c, RectF f, ClockState s) {
        bg.setShader(new RadialGradient(f.centerX(), f.centerY(), Math.max(f.width(), f.height()) * 0.75f,
                0xFF2A1260, 0xFF07031A, Shader.TileMode.CLAMP));
        c.drawRect(f, bg);
        float t = s.anim / 1000f;
        for (int i = 0; i < 160; i++) {
            float tw = 0.5f + 0.5f * (float) Math.sin(t * (1 + rand(i * 3) * 2) + i);
            star.setColor(withAlpha(i % 9 == 0 ? LIME : 0xFFFFFFFF, (int) (60 + 150 * tw)));
            c.drawCircle(f.left + rand(i * 3 + 1) * f.width(), f.top + rand(i * 3 + 2) * f.height(),
                    Math.max(1f, Math.min(f.width(), f.height()) * 0.002f * (0.5f + rand(i))), star);
        }
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        float m = Math.min(r.width(), r.height());
        RectF panel = new RectF(r.centerX() - Math.min(r.width() * 0.44f, m * 0.9f), r.centerY() - m * 0.36f,
                r.centerX() + Math.min(r.width() * 0.44f, m * 0.9f), r.centerY() + m * 0.36f);
        float rad = panel.height() * 0.22f;

        // purple trim and white armour plate
        plate.setShader(null);
        plate.setColor(PURPLE);
        plate.setShadowLayer(m * 0.03f, 0, m * 0.01f, 0xAA000000);
        c.drawRoundRect(new RectF(panel.left - m * 0.03f, panel.top - m * 0.03f, panel.right + m * 0.03f,
                panel.bottom + m * 0.03f), rad * 1.1f, rad * 1.1f, plate);
        plate.clearShadowLayer();
        plate.setShader(new LinearGradient(0, panel.top, 0, panel.bottom, 0xFFFFFFFF, 0xFFC9CCD6,
                Shader.TileMode.CLAMP));
        c.drawRoundRect(panel, rad, rad, plate);
        // lime green accent stripes
        plate.setShader(null);
        plate.setColor(0xFF4FC21A);
        c.drawRoundRect(new RectF(panel.left + rad * 0.3f, panel.bottom - m * 0.075f,
                panel.left + panel.width() * 0.42f, panel.bottom - m * 0.045f), m, m, plate);
        c.drawRoundRect(new RectF(panel.right - panel.width() * 0.42f, panel.bottom - m * 0.075f,
                panel.right - rad * 0.3f, panel.bottom - m * 0.045f), m, m, plate);

        // dark LCD screen
        RectF scr = new RectF(panel.left + panel.width() * 0.07f, panel.top + panel.height() * 0.2f,
                panel.right - panel.width() * 0.24f, panel.bottom - panel.height() * 0.24f);
        screen.setShader(new LinearGradient(0, scr.top, 0, scr.bottom, 0xFF0E2210, 0xFF061206,
                Shader.TileMode.CLAMP));
        c.drawRoundRect(scr, m * 0.04f, m * 0.04f, screen);
        screen.setShader(null);
        screen.setStyle(Paint.Style.STROKE);
        screen.setStrokeWidth(m * 0.012f);
        screen.setColor(0xFF3A3F4A);
        c.drawRoundRect(scr, m * 0.04f, m * 0.04f, screen);
        screen.setStyle(Paint.Style.FILL);

        layoutStandard(layout, scr, s, main, small, date, 0.72f);
        if (layout.date != null) layout.date = layout.date.toUpperCase();
        main.setColor(LIME);
        main.setShadowLayer(layout.timeCap * 0.12f, 0, 0, LIME);
        small.setColor(LIME);
        date.setColor(withAlpha(LIME, 210));
        layout.draw(c, main, small, date);

        // three round buttons: red, green, blue
        int[] cols = {0xFFE53935, 0xFF43D12B, 0xFF2D8CFF};
        float bx = panel.right - panel.width() * 0.12f;
        float br = Math.min(panel.width() * 0.045f, panel.height() * 0.09f);
        for (int i = 0; i < 3; i++) {
            float by = scr.top + scr.height() * (0.18f + 0.32f * i);
            btn.setShader(new RadialGradient(bx - br * 0.3f, by - br * 0.3f, br * 1.4f, 0xFFFFFFFF, cols[i],
                    Shader.TileMode.CLAMP));
            btn.setShadowLayer(br * 0.3f, 0, br * 0.15f, 0x88000000);
            c.drawCircle(bx, by, br, btn);
        }
        btn.clearShadowLayer();

        label.setColor(PURPLE);
        label.setTextSize(panel.height() * 0.07f);
        c.drawText("SPACE RANGER", scr.centerX(), panel.top + panel.height() * 0.13f, label);
    }
}
