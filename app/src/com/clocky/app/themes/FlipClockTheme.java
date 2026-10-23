package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import com.clocky.app.ClockState;

/** Retro split-flap clock with an animated flip when a card changes. */
public class FlipClockTheme extends ClockTheme {

    private static final long FLIP_MS = 600;

    private final Paint card = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint digits = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shade = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bg = new Paint();

    /** Per card: current value, previous value, time it changed. */
    private final String[] cur = new String[3];
    private final String[] prev = new String[3];
    private final long[] changed = new long[3];
    private long lastAnim;

    public FlipClockTheme() {
        digits.setTypeface(font("sans-serif-condensed", Typeface.BOLD));
        digits.setFontFeatureSettings("tnum");
        digits.setTextAlign(Paint.Align.CENTER);
        digits.setColor(0xFFEDEDED);
        label.setTypeface(font("sans-serif-condensed", Typeface.BOLD));
        label.setColor(0xFFBDBDBD);
        line.setColor(0xFF050505);
    }

    @Override public String id() { return "flip"; }
    @Override public String name() { return "Flip Clock"; }

    @Override
    public boolean animated(ClockState s) {
        for (int i = 0; i < 3; i++) {
            if (s.anim - changed[i] < FLIP_MS + 50) return true;
        }
        return false;
    }

    @Override
    protected int auxColor(ClockState s) {
        return 0xFFE0E0E0;
    }

    @Override
    public void drawBackground(Canvas c, RectF full, ClockState s) {
        bg.setShader(new LinearGradient(0, full.top, 0, full.bottom, 0xFF1C1C1E, 0xFF070707,
                Shader.TileMode.CLAMP));
        c.drawRect(full, bg);
    }

    private void update(int i, String v, long anim) {
        // a big jump in time (e.g. theme just opened) shouldn't animate
        boolean fresh = anim - lastAnim > 2000;
        if (cur[i] == null || fresh) {
            cur[i] = v;
            prev[i] = v;
            changed[i] = 0;
        } else if (!cur[i].equals(v)) {
            prev[i] = cur[i];
            cur[i] = v;
            changed[i] = anim;
        }
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        update(0, s.use24h ? s.hhPadded() : s.hh(), s.anim);
        update(1, s.mm(), s.anim);
        update(2, s.ss(), s.anim);
        lastAnim = s.anim;

        // card proportions: width 1, height 1.15
        float cardH = 1.15f, gap = 0.1f, secScale = 0.42f;
        float totalW = 2 + gap + (s.showSeconds ? gap + secScale : 0);
        float dateH = s.dateInClock ? 0.3f : 0f;
        float u = Math.min(r.width() * 0.9f / totalW, r.height() * 0.82f / (cardH + dateH));
        float w = totalW * u;
        float x = r.centerX() - w / 2f;
        float top = r.centerY() - (cardH + dateH) * u / 2f;

        drawCard(c, new RectF(x, top, x + u, top + cardH * u), 0, s);
        if (!s.use24h) {
            label.setTextSize(u * 0.09f);
            label.setTextAlign(Paint.Align.LEFT);
            c.drawText(s.ampm(), x + u * 0.06f, top + u * 0.13f, label);
        }
        x += u + gap * u;
        drawCard(c, new RectF(x, top, x + u, top + cardH * u), 1, s);
        x += u + gap * u;
        if (s.showSeconds) {
            float sh = cardH * u * secScale;
            float sb = top + cardH * u;
            drawCard(c, new RectF(x, sb - sh, x + u * secScale, sb), 2, s);
        }
        if (s.dateInClock) {
            label.setTextAlign(Paint.Align.CENTER);
            label.setLetterSpacing(0.3f);
            String d = s.dateText.toUpperCase();
            fitText(label, d, w, u * 0.11f);
            c.drawText(d, r.centerX(), top + cardH * u + u * 0.22f, label);
            label.setLetterSpacing(0f);
        }
    }

    private void drawCard(Canvas c, RectF rc, int i, ClockState s) {
        float t = changed[i] == 0 ? 1f : Math.min(1f, (s.anim - changed[i]) / (float) FLIP_MS);
        String nv = cur[i], ov = prev[i];
        float mid = rc.centerY();

        // static halves: new top, old bottom (until the flap lands)
        drawHalf(c, rc, nv, true, 1f, 0);
        drawHalf(c, rc, t >= 1f ? nv : ov, false, 1f, 0);

        if (t < 1f) {
            if (t < 0.5f) {
                float k = t / 0.5f;
                k = k * k; // accelerate like gravity
                drawHalf(c, rc, ov, true, 1f - k, (int) (k * 160));
            } else {
                float k = (t - 0.5f) / 0.5f;
                k = 1f - (1f - k) * (1f - k);
                drawHalf(c, rc, nv, false, k, (int) ((1f - k) * 160));
            }
        }

        // split line and hinge pins
        line.setStrokeWidth(Math.max(2f, rc.height() * 0.012f));
        c.drawLine(rc.left, mid, rc.right, mid, line);
        card.setShader(null);
        card.setColor(0xFF0A0A0A);
        float pin = rc.width() * 0.025f;
        c.drawRoundRect(new RectF(rc.left - pin, mid - pin * 3, rc.left + pin, mid + pin * 3), pin, pin, card);
        c.drawRoundRect(new RectF(rc.right - pin, mid - pin * 3, rc.right + pin, mid + pin * 3), pin, pin, card);
    }

    /** Draws one half of a card, optionally squashed vertically towards the middle. */
    private void drawHalf(Canvas c, RectF rc, String v, boolean top, float scaleY, int darken) {
        if (scaleY <= 0.001f) return;
        float mid = rc.centerY();
        float rad = rc.width() * 0.06f;
        c.save();
        if (top) c.clipRect(rc.left - 1, rc.top - 1, rc.right + 1, mid);
        else c.clipRect(rc.left - 1, mid, rc.right + 1, rc.bottom + 1);
        c.scale(1f, scaleY, rc.centerX(), mid);

        card.setShader(new LinearGradient(0, rc.top, 0, rc.bottom,
                new int[]{0xFF2E2E30, 0xFF262628, 0xFF1D1D1F, 0xFF161618},
                new float[]{0f, 0.5f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        c.drawRoundRect(rc, rad, rad, card);

        fitText(digits, "00", rc.width() * 0.84f, rc.height() * 0.74f);
        c.drawText(v, rc.centerX(), centerBaseline(digits, mid), digits);

        if (darken > 0) {
            shade.setColor(withAlpha(0xFF000000, darken));
            c.drawRoundRect(rc, rad, rad, shade);
        }
        c.restore();
    }
}
