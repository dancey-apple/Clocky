package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

import com.clocky.app.ClockState;

/** Dot-matrix LED display with a classic 5x7 font. */
public class LedMatrixTheme extends ClockTheme {

    /** 5x7 glyphs, column-major, bit 0 = top row. */
    private static int[] glyph(char ch) {
        switch (ch) {
            case '0': return new int[]{0x3E, 0x51, 0x49, 0x45, 0x3E};
            case '1': return new int[]{0x00, 0x42, 0x7F, 0x40, 0x00};
            case '2': return new int[]{0x42, 0x61, 0x51, 0x49, 0x46};
            case '3': return new int[]{0x21, 0x41, 0x45, 0x4B, 0x31};
            case '4': return new int[]{0x18, 0x14, 0x12, 0x7F, 0x10};
            case '5': return new int[]{0x27, 0x45, 0x45, 0x45, 0x39};
            case '6': return new int[]{0x3C, 0x4A, 0x49, 0x49, 0x30};
            case '7': return new int[]{0x01, 0x71, 0x09, 0x05, 0x03};
            case '8': return new int[]{0x36, 0x49, 0x49, 0x49, 0x36};
            case '9': return new int[]{0x06, 0x49, 0x49, 0x29, 0x1E};
            case ':': return new int[]{0x36, 0x36};
            case '.': return new int[]{0x60, 0x60};
            case '-': return new int[]{0x08, 0x08, 0x08};
            case '/': return new int[]{0x20, 0x10, 0x08, 0x04, 0x02};
            case ' ': return new int[]{0x00, 0x00, 0x00};
            case 'A': return new int[]{0x7E, 0x11, 0x11, 0x11, 0x7E};
            case 'B': return new int[]{0x7F, 0x49, 0x49, 0x49, 0x36};
            case 'C': return new int[]{0x3E, 0x41, 0x41, 0x41, 0x22};
            case 'D': return new int[]{0x7F, 0x41, 0x41, 0x22, 0x1C};
            case 'E': return new int[]{0x7F, 0x49, 0x49, 0x49, 0x41};
            case 'F': return new int[]{0x7F, 0x09, 0x09, 0x01, 0x01};
            case 'G': return new int[]{0x3E, 0x41, 0x41, 0x51, 0x32};
            case 'H': return new int[]{0x7F, 0x08, 0x08, 0x08, 0x7F};
            case 'I': return new int[]{0x00, 0x41, 0x7F, 0x41, 0x00};
            case 'J': return new int[]{0x20, 0x40, 0x41, 0x3F, 0x01};
            case 'K': return new int[]{0x7F, 0x08, 0x14, 0x22, 0x41};
            case 'L': return new int[]{0x7F, 0x40, 0x40, 0x40, 0x40};
            case 'M': return new int[]{0x7F, 0x02, 0x04, 0x02, 0x7F};
            case 'N': return new int[]{0x7F, 0x04, 0x08, 0x10, 0x7F};
            case 'O': return new int[]{0x3E, 0x41, 0x41, 0x41, 0x3E};
            case 'P': return new int[]{0x7F, 0x09, 0x09, 0x09, 0x06};
            case 'Q': return new int[]{0x3E, 0x41, 0x51, 0x21, 0x5E};
            case 'R': return new int[]{0x7F, 0x09, 0x19, 0x29, 0x46};
            case 'S': return new int[]{0x46, 0x49, 0x49, 0x49, 0x31};
            case 'T': return new int[]{0x01, 0x01, 0x7F, 0x01, 0x01};
            case 'U': return new int[]{0x3F, 0x40, 0x40, 0x40, 0x3F};
            case 'V': return new int[]{0x1F, 0x20, 0x40, 0x20, 0x1F};
            case 'W': return new int[]{0x7F, 0x20, 0x18, 0x20, 0x7F};
            case 'X': return new int[]{0x63, 0x14, 0x08, 0x14, 0x63};
            case 'Y': return new int[]{0x03, 0x04, 0x78, 0x04, 0x03};
            case 'Z': return new int[]{0x61, 0x51, 0x49, 0x45, 0x43};
            default: return new int[]{0x00, 0x00, 0x00};
        }
    }

    private final Paint on = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint off = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint panel = new Paint(Paint.ANTI_ALIAS_FLAG);

    @Override public String id() { return "led"; }
    @Override public String name() { return "LED Matrix"; }
    @Override public boolean supportsColor() { return true; }
    @Override public int defaultColorIndex() { return 3; }

    @Override
    public void drawBackground(Canvas c, RectF full, ClockState s) {
        c.drawColor(0xFF050505);
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        String time = s.hhPadded() + ":" + s.mm();
        if (!s.use24h && s.hour12 < 10) time = " " + s.hour12 + ":" + s.mm();
        if (s.showSeconds) time += ":" + s.ss();
        String sub = null;
        if (s.dateInClock || !s.use24h) {
            StringBuilder b = new StringBuilder();
            if (s.dateInClock) b.append(asciiUpper(s.shortDate.length() > 0
                    ? dayAbbrev(s) + " " + s.shortDate : ""));
            if (!s.use24h) {
                if (b.length() > 0) b.append("  ");
                b.append(s.ampm());
            }
            sub = b.toString();
        }

        int timeCols = columns(time);
        int subCols = sub != null ? columns(sub) : 0;
        // main rows: 7, plus a 2-row gap and 7 rows at half pitch for the sub line
        float rowsMain = 7 + 2;  // includes 1 row padding top and bottom
        float subScale = 0.5f;
        float rowsSub = sub != null ? (7 + 2) * subScale : 0;
        float pitch = Math.min(r.width() * 0.92f / (timeCols + 2),
                r.height() * 0.85f / (rowsMain + rowsSub));
        if (sub != null) {
            // keep the sub line inside the screen as well
            pitch = Math.min(pitch, r.width() * 0.92f / ((subCols + 2) * subScale));
        }

        float blockH = (rowsMain + rowsSub) * pitch;
        float top = r.centerY() - blockH / 2f;

        on.setColor(s.color);
        on.setShadowLayer(pitch * 0.45f, 0, 0, s.color);
        off.setColor(withAlpha(s.color, 20));

        // backing panel
        float pw = (timeCols + 2) * pitch;
        panel.setColor(0xFF0B0B0B);
        RectF pr = new RectF(r.centerX() - pw / 2f, top, r.centerX() + pw / 2f, top + rowsMain * pitch);
        c.drawRoundRect(pr, pitch * 0.6f, pitch * 0.6f, panel);
        drawLine(c, time, r.centerX(), top + pitch, pitch, true);

        if (sub != null) {
            float sp = pitch * subScale;
            float sw = (subCols + 2) * sp;
            RectF sr = new RectF(r.centerX() - sw / 2f, top + rowsMain * pitch + sp,
                    r.centerX() + sw / 2f, top + rowsMain * pitch + sp * 9);
            c.drawRoundRect(sr, sp * 0.6f, sp * 0.6f, panel);
            on.setShadowLayer(sp * 0.45f, 0, 0, s.color);
            drawLine(c, sub, r.centerX(), sr.top + sp, sp, true);
        }
    }

    private static String dayAbbrev(ClockState s) {
        String d = s.dayName;
        return d.length() > 3 ? d.substring(0, 3) : d;
    }

    /** The 5x7 font only covers ASCII; strip accents etc. to something drawable. */
    private static String asciiUpper(String in) {
        String u = in.toUpperCase();
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < u.length(); i++) {
            char ch = u.charAt(i);
            b.append(ch < 128 ? ch : ' ');
        }
        return b.toString();
    }

    private static int columns(String text) {
        int cols = 0;
        for (int i = 0; i < text.length(); i++) {
            cols += glyph(text.charAt(i)).length;
            if (i < text.length() - 1) cols += 1;
        }
        return cols;
    }

    private void drawLine(Canvas c, String text, float cx, float top, float pitch, boolean ghosts) {
        int cols = columns(text);
        float x = cx - cols * pitch / 2f;
        float rad = pitch * 0.38f;
        for (int i = 0; i < text.length(); i++) {
            int[] g = glyph(text.charAt(i));
            for (int col = 0; col < g.length; col++) {
                for (int row = 0; row < 7; row++) {
                    boolean lit = (g[col] & (1 << row)) != 0;
                    if (!lit && !ghosts) continue;
                    c.drawCircle(x + col * pitch + pitch / 2f, top + row * pitch + pitch / 2f,
                            rad, lit ? on : off);
                }
            }
            x += g.length * pitch;
            if (i < text.length() - 1) {
                if (ghosts) {
                    for (int row = 0; row < 7; row++) {
                        c.drawCircle(x + pitch / 2f, top + row * pitch + pitch / 2f, rad, off);
                    }
                }
                x += pitch;
            }
        }
    }
}
