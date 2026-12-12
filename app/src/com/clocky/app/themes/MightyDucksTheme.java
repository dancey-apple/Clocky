package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import com.clocky.app.ClockState;

/** Hockey rink with an arena scoreboard and a puck sliding across the ice. */
public class MightyDucksTheme extends ClockTheme {

    private static final int JADE = 0xFF00857C;
    private static final int EGGPLANT = 0xFF4B1F6F;
    private static final int AMBER = 0xFFFFB31A;

    private final Paint ice = new Paint();
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint board = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint puck = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TimeLayout layout = new TimeLayout();

    public MightyDucksTheme() {
        main.setTypeface(font("sans-serif-condensed", Typeface.BOLD));
        main.setFontFeatureSettings("tnum");
        small.setTypeface(font("sans-serif-condensed", Typeface.BOLD));
        date.setTypeface(font("sans-serif-condensed", Typeface.BOLD));
        date.setLetterSpacing(0.2f);
        label.setTypeface(font("sans-serif-condensed", Typeface.BOLD));
        label.setTextAlign(Paint.Align.CENTER);
        label.setLetterSpacing(0.3f);
    }

    @Override public String id() { return "ducks"; }
    @Override public String name() { return "Mighty Ducks"; }
    @Override public boolean animated(ClockState s) { return true; }
    @Override protected int auxColor(ClockState s) { return EGGPLANT; }
    @Override protected int weatherColor(ClockState s) { return EGGPLANT; }
    @Override protected Typeface auxTypeface() { return font("sans-serif-condensed", Typeface.BOLD); }

    @Override
    public void drawBackground(Canvas c, RectF f, ClockState s) {
        ice.setShader(new LinearGradient(0, f.top, 0, f.bottom, 0xFFF4FAFF, 0xFFD5E6F2, Shader.TileMode.CLAMP));
        c.drawRect(f, ice);
        float m = Math.min(f.width(), f.height());
        float sw = m * 0.012f;
        line.setStyle(Paint.Style.STROKE);
        // centre red line and blue lines
        line.setStrokeWidth(sw * 1.6f);
        line.setColor(0xCCD32F2F);
        c.drawLine(f.centerX(), f.top, f.centerX(), f.bottom, line);
        line.setColor(0xCC1E5BD8);
        c.drawLine(f.left + f.width() * 0.2f, f.top, f.left + f.width() * 0.2f, f.bottom, line);
        c.drawLine(f.right - f.width() * 0.2f, f.top, f.right - f.width() * 0.2f, f.bottom, line);
        // centre circle and face-off spots
        line.setStrokeWidth(sw * 0.8f);
        line.setColor(0x991E5BD8);
        c.drawCircle(f.centerX(), f.centerY(), m * 0.3f, line);
        line.setStyle(Paint.Style.FILL);
        line.setColor(0xCCD32F2F);
        float[] fx = {0.1f, 0.9f};
        for (float x : fx) {
            for (float y : new float[]{0.25f, 0.75f}) {
                c.drawCircle(f.left + f.width() * x, f.top + f.height() * y, m * 0.018f, line);
                line.setStyle(Paint.Style.STROKE);
                c.drawCircle(f.left + f.width() * x, f.top + f.height() * y, m * 0.11f, line);
                line.setStyle(Paint.Style.FILL);
            }
        }
        // skate scratches
        line.setStrokeWidth(Math.max(1f, sw * 0.15f));
        line.setColor(0x22000000);
        for (int i = 0; i < 40; i++) {
            float x = f.left + rand(i * 4) * f.width(), y = f.top + rand(i * 4 + 1) * f.height();
            float len = m * (0.05f + rand(i * 4 + 2) * 0.15f), a = rand(i * 4 + 3) * 0.6f - 0.3f;
            c.drawLine(x, y, x + len, y + len * a, line);
        }
        // the puck slides back and forth along the bottom
        float t = (s.anim / 1000f) % 6f / 6f;
        float k = t < 0.5f ? t * 2 : 2 - t * 2;
        k = k * k * (3 - 2 * k);
        float px = f.left + f.width() * (0.1f + 0.8f * k);
        float py = f.bottom - f.height() * 0.1f;
        puck.setColor(0x33000000);
        c.drawOval(new RectF(px - m * 0.045f, py - m * 0.01f, px + m * 0.05f, py + m * 0.035f), puck);
        puck.setColor(0xFF111111);
        c.drawOval(new RectF(px - m * 0.045f, py - m * 0.03f, px + m * 0.045f, py + m * 0.012f), puck);
        puck.setColor(0xFF333333);
        c.drawOval(new RectF(px - m * 0.045f, py - m * 0.04f, px + m * 0.045f, py), puck);
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        float m = Math.min(r.width(), r.height());
        float bw = Math.min(r.width() * 0.86f, m * 1.6f), bh = m * 0.62f;
        RectF b = new RectF(r.centerX() - bw / 2f, r.centerY() - bh / 2f, r.centerX() + bw / 2f, r.centerY() + bh / 2f);
        board.setColor(EGGPLANT);
        board.setShadowLayer(m * 0.03f, 0, m * 0.015f, 0x66000000);
        c.drawRoundRect(b, m * 0.04f, m * 0.04f, board);
        board.clearShadowLayer();
        RectF in = new RectF(b.left + m * 0.03f, b.top + bh * 0.2f, b.right - m * 0.03f, b.bottom - m * 0.03f);
        board.setColor(0xFF0A0A0A);
        c.drawRoundRect(in, m * 0.02f, m * 0.02f, board);
        board.setColor(JADE);
        c.drawRect(b.left + m * 0.03f, b.top + bh * 0.16f, b.right - m * 0.03f, b.top + bh * 0.19f, board);

        label.setColor(0xFFFFFFFF);
        label.setTextSize(bh * 0.09f);
        String lt = "HOME   •   PERIOD " + Math.min(3, 1 + s.hour24 / 8) + "   •   GUEST";
        fitText(label, lt, b.width() * 0.8f, bh * 0.07f);
        c.drawText(lt, b.centerX(), b.top + bh * 0.115f, label);

        layoutStandard(layout, in, s, main, small, date, 0.72f);
        if (layout.date != null) layout.date = layout.date.toUpperCase();
        main.setColor(AMBER);
        main.setShadowLayer(layout.timeCap * 0.08f, 0, 0, 0xFFFF8A00);
        small.setColor(0xFFFF3D3D);
        small.setShadowLayer(layout.timeCap * 0.06f, 0, 0, 0xFFFF0000);
        date.setColor(0xFFFFFFFF);
        layout.draw(c, main, small, date);
    }
}
