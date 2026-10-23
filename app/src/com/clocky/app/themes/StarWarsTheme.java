package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;

import com.clocky.app.ClockState;

/** Deep-space starfield with the time in tilted yellow "opening crawl" lettering. */
public class StarWarsTheme extends ClockTheme {

    private static final int YELLOW = 0xFFFFE81F;
    private static final int STARS = 320;

    private final Paint star = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint streak = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint blue = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TimeLayout layout = new TimeLayout();
    private final Matrix persp = new Matrix();

    public StarWarsTheme() {
        Typeface bold = font("sans-serif-condensed", Typeface.BOLD);
        main.setTypeface(bold);
        main.setFontFeatureSettings("tnum");
        small.setTypeface(bold);
        small.setFontFeatureSettings("tnum");
        date.setTypeface(bold);
        date.setLetterSpacing(0.25f);
        blue.setTypeface(font("sans-serif", Typeface.NORMAL));
        blue.setColor(0xFF4BD5EE);
        blue.setTextAlign(Paint.Align.CENTER);
        streak.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override public String id() { return "starwars"; }
    @Override public String name() { return "Star Wars"; }
    @Override public boolean animated(ClockState s) { return true; }

    @Override
    protected int auxColor(ClockState s) {
        return YELLOW;
    }

    @Override
    protected Typeface auxTypeface() {
        return font("sans-serif-condensed", Typeface.BOLD);
    }

    @Override
    public void drawBackground(Canvas c, RectF f, ClockState s) {
        c.drawColor(0xFF000000);
        float t = s.anim / 1000f;
        float base = Math.max(1.2f, Math.min(f.width(), f.height()) * 0.0018f);
        for (int i = 0; i < STARS; i++) {
            // very slow drift to the left
            float x = (rand(i * 5) - t * 0.002f * (0.5f + rand(i * 5 + 4))) % 1f;
            if (x < 0) x += 1f;
            float y = rand(i * 5 + 1);
            float size = base * (0.4f + rand(i * 5 + 2) * rand(i * 5 + 2) * 2.2f);
            float tw = 0.55f + 0.45f * (float) Math.sin(t * (0.6f + rand(i * 5 + 3) * 2.5f) + i);
            int a = (int) (255 * tw * (0.4f + 0.6f * rand(i * 5 + 3)));
            int tint = i % 11 == 0 ? 0xFFBFD8FF : (i % 13 == 0 ? 0xFFFFE6C0 : 0xFFFFFFFF);
            star.setColor(withAlpha(tint, a));
            c.drawCircle(f.left + x * f.width(), f.top + y * f.height(), size, star);
        }

        // every ~40s a short jump to lightspeed
        float cycle = t % 40f;
        if (cycle < 1.6f) {
            float k = cycle / 1.6f;
            float amt = (float) Math.sin(k * Math.PI);
            float cx = f.centerX(), cy = f.centerY();
            streak.setStrokeWidth(base);
            for (int i = 0; i < 120; i++) {
                double ang = rand(i * 9 + 7) * Math.PI * 2;
                float r0 = Math.max(f.width(), f.height()) * (0.05f + rand(i * 9 + 8) * 0.5f);
                float r1 = r0 + Math.max(f.width(), f.height()) * 0.4f * amt;
                float dx = (float) Math.cos(ang), dy = (float) Math.sin(ang);
                streak.setColor(withAlpha(0xFFDDEEFF, (int) (200 * amt)));
                c.drawLine(cx + dx * r0, cy + dy * r0, cx + dx * r1, cy + dy * r1, streak);
            }
        }
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        layoutStandard(layout, r, s, main, small, date, 0.6f);
        if (layout.date != null) layout.date = layout.date.toUpperCase();

        // trapezoid perspective: top edge narrower, like text receding into space
        float l = layout.left - layout.timeCap * 0.1f;
        float rr = layout.left + layout.timeW + (layout.sec != null || layout.ampm != null
                ? (layout.sideX - layout.left - layout.timeW) + small.measureText("00") : 0);
        float top = layout.top, bot = layout.bottom;
        float w = rr - l;
        float inset = w * 0.12f;
        float[] src = {l, top, rr, top, rr, bot, l, bot};
        float[] dst = {l + inset, top + (bot - top) * 0.08f, rr - inset, top + (bot - top) * 0.08f,
                rr, bot, l, bot};
        persp.setPolyToPoly(src, 0, dst, 0, 4);

        c.save();
        c.concat(persp);
        main.setColor(YELLOW);
        main.setShadowLayer(layout.timeCap * 0.05f, 0, 0, 0x88FFC800);
        small.setColor(YELLOW);
        date.setColor(YELLOW);
        layout.draw(c, main, small, date);
        c.restore();

        blue.setTextSize(Math.max(10f, layout.timeCap * 0.1f));
        blue.setLetterSpacing(0.15f);
        c.drawText("GALACTIC STANDARD TIME", r.centerX(), layout.top - layout.timeCap * 0.12f, blue);
    }
}
