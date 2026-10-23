package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

import com.clocky.app.ClockState;

/** Classic seven-segment alarm clock with unlit "ghost" segments. */
public class DigitalClassicTheme extends ClockTheme {

    // bit 0 = a (top) ... bit 6 = g (middle)
    private static final int[] DIGITS = {0x3F, 0x06, 0x5B, 0x4F, 0x66, 0x6D, 0x7D, 0x07, 0x7F, 0x6F};

    private final Paint on = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint off = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bg = new Paint();
    private final Path[] segs = new Path[7];
    private float segW = -1, segH = -1;

    @Override public String id() { return "digital"; }
    @Override public String name() { return "Digital Classic"; }
    @Override public boolean supportsColor() { return true; }

    @Override
    public void drawBackground(Canvas c, RectF full, ClockState s) {
        c.drawColor(0xFF000000);
        bg.setShader(new RadialGradient(full.centerX(), full.centerY(),
                Math.max(full.width(), full.height()) * 0.6f,
                withAlpha(s.color, 26), 0x00000000, Shader.TileMode.CLAMP));
        c.drawRect(full, bg);
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        boolean side = s.showSeconds || !s.use24h;
        // all measurements in "digit widths"
        float digitH = 1.8f, gap = 0.3f, colonW = 0.75f;
        float smallScale = 0.45f;
        float sideW = side ? 0.35f + 2 * smallScale + gap * smallScale : 0f;
        float totalW = 4 + 2 * gap + colonW + sideW;
        float dateH = s.dateInClock ? 0.6f : 0f;
        float u = Math.min(r.width() * 0.84f / totalW, r.height() * 0.8f / (digitH + dateH));

        float w = totalW * u;
        float x = r.centerX() - w / 2f;
        float top = r.centerY() - (digitH + dateH) * u / 2f;
        float dh = digitH * u;

        on.setColor(s.color);
        on.setShadowLayer(u * 0.12f, 0, 0, withAlpha(s.color, 200));
        off.setColor(withAlpha(s.color, 22));

        int h = s.displayHour();
        boolean blankLead = !s.use24h && h < 10;
        drawDigit(c, x, top, u, dh, blankLead ? -1 : h / 10, 0.09f);
        x += u + gap * u;
        drawDigit(c, x, top, u, dh, h % 10, 0.09f);
        x += u;

        // colon, blinking with the seconds
        boolean colonOn = s.millis < 500 || !s.showSeconds;
        float cr = u * 0.11f;
        float cx = x + colonW * u / 2f;
        Paint cp = colonOn ? on : off;
        c.drawCircle(cx + u * 0.03f, top + dh * 0.32f, cr, cp);
        c.drawCircle(cx - u * 0.03f, top + dh * 0.68f, cr, cp);
        x += colonW * u;

        drawDigit(c, x, top, u, dh, s.minute / 10, 0.09f);
        x += u + gap * u;
        drawDigit(c, x, top, u, dh, s.minute % 10, 0.09f);
        x += u;

        if (side) {
            x += 0.35f * u;
            float su = u * smallScale;
            float sdh = digitH * su;
            if (s.showSeconds) {
                float sy = top + dh - sdh;
                drawDigit(c, x, sy, su, sdh, s.second / 10, 0.09f);
                drawDigit(c, x + su + gap * su, sy, su, sdh, s.second % 10, 0.09f);
            }
            if (!s.use24h) {
                text.setTypeface(font("sans-serif-condensed", android.graphics.Typeface.BOLD));
                text.setTextAlign(Paint.Align.LEFT);
                text.setTextSize(u * 0.42f);
                text.setLetterSpacing(0.1f);
                text.setShadowLayer(u * 0.08f, 0, 0, s.color);
                text.setColor(s.color);
                float ty = top + capHeight(text);
                c.drawText(s.pm ? "PM" : "AM", x + su * 0.1f, ty, text);
            }
        }

        if (s.dateInClock) {
            text.setTypeface(font("sans-serif-condensed", android.graphics.Typeface.NORMAL));
            text.setTextAlign(Paint.Align.CENTER);
            text.setLetterSpacing(0.25f);
            text.setColor(withAlpha(s.color, 210));
            text.setShadowLayer(u * 0.08f, 0, 0, withAlpha(s.color, 160));
            String d = s.dateText.toUpperCase();
            fitText(text, d, w, u * 0.32f);
            c.drawText(d, r.centerX(), top + dh + u * 0.25f + capHeight(text), text);
            text.setLetterSpacing(0f);
        }
    }

    private void drawDigit(Canvas c, float x, float y, float w, float h, int digit, float slant) {
        float t = w * 0.2f;
        if (segW != w || segH != h) buildSegments(w, h, t);
        int mask = digit < 0 ? 0 : DIGITS[digit];
        c.save();
        c.translate(x, y);
        // slant around the vertical centre, like most LED clocks
        c.translate(0, h / 2f);
        c.skew(-slant, 0);
        c.translate(0, -h / 2f);
        for (int i = 0; i < 7; i++) {
            c.drawPath(segs[i], (mask & (1 << i)) != 0 ? on : off);
        }
        c.restore();
    }

    private void buildSegments(float w, float h, float t) {
        segW = w;
        segH = h;
        float g = t * 0.14f;
        float ht = t / 2f;
        segs[0] = hSeg(ht + g, w - ht - g, ht, t);
        segs[1] = vSeg(w - ht, ht + g, h / 2f - g, t);
        segs[2] = vSeg(w - ht, h / 2f + g, h - ht - g, t);
        segs[3] = hSeg(ht + g, w - ht - g, h - ht, t);
        segs[4] = vSeg(ht, h / 2f + g, h - ht - g, t);
        segs[5] = vSeg(ht, ht + g, h / 2f - g, t);
        segs[6] = hSeg(ht + g, w - ht - g, h / 2f, t);
    }

    private static Path hSeg(float x1, float x2, float y, float t) {
        float ht = t / 2f;
        Path p = new Path();
        p.moveTo(x1, y);
        p.lineTo(x1 + ht, y - ht);
        p.lineTo(x2 - ht, y - ht);
        p.lineTo(x2, y);
        p.lineTo(x2 - ht, y + ht);
        p.lineTo(x1 + ht, y + ht);
        p.close();
        return p;
    }

    private static Path vSeg(float x, float y1, float y2, float t) {
        float ht = t / 2f;
        Path p = new Path();
        p.moveTo(x, y1);
        p.lineTo(x + ht, y1 + ht);
        p.lineTo(x + ht, y2 - ht);
        p.lineTo(x, y2);
        p.lineTo(x - ht, y2 - ht);
        p.lineTo(x - ht, y1 + ht);
        p.close();
        return p;
    }
}
