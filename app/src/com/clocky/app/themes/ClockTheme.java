package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;

import com.clocky.app.ClockState;
import com.clocky.app.Weather;

/**
 * Base class for every clock face.
 *
 * Drawing happens in up to three passes:
 *  1. {@link #drawBackground} fills the whole screen.
 *  2. {@link #drawClock} draws the time inside the clock rect (whole screen, or the
 *     top half when the phone is half folded).
 *  3. {@link #drawAux} draws date / alarm / battery in the bottom half, only in split mode.
 */
public abstract class ClockTheme {

    /** Palette offered for themes that support a user colour. */
    public static final int[] COLORS = {
            0xFFFF2A2A, 0xFF39FF14, 0xFF2E9BFF, 0xFFFFB000, 0xFFF2F2F2,
            0xFF00F0FF, 0xFFB04DFF, 0xFFFF3FA4, 0xFFFF6A00, 0xFFFFE81F,
    };
    public static final String[] COLOR_NAMES = {
            "Red", "Green", "Blue", "Amber", "White",
            "Cyan", "Purple", "Pink", "Orange", "Yellow",
    };

    protected final Rect tmpRect = new Rect();

    /** Stable identifier used for saved preferences. */
    public abstract String id();

    /** Name shown in the picker. */
    public abstract String name();

    /** Whether the user can pick a colour for this theme. */
    public boolean supportsColor() {
        return false;
    }

    /** Index into {@link #COLORS} used until the user picks one. */
    public int defaultColorIndex() {
        return 0;
    }

    /** True if the face needs to be redrawn every frame rather than twice a second. */
    public boolean animated(ClockState s) {
        return false;
    }

    public void drawBackground(Canvas c, RectF full, ClockState s) {
        c.drawColor(Color.BLACK);
    }

    public abstract void drawClock(Canvas c, RectF r, ClockState s);

    /** Colour for the info panel in split mode. */
    protected int auxColor(ClockState s) {
        return s.color;
    }

    protected Typeface auxTypeface() {
        return Typeface.create("sans-serif-light", Typeface.NORMAL);
    }

    private final Paint auxBig = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint auxSmall = new Paint(Paint.ANTI_ALIAS_FLAG);

    /** Info panel for the bottom half when the device is half folded. */
    public void drawAux(Canvas c, RectF r, ClockState s) {
        int col = auxColor(s);
        Typeface tf = auxTypeface();
        auxBig.setTypeface(tf);
        auxBig.setColor(col);
        auxBig.setTextAlign(Paint.Align.CENTER);
        auxBig.setShadowLayer(r.height() * 0.02f, 0, 0, withAlpha(col, 140));
        auxSmall.setTypeface(tf);
        auxSmall.setColor(withAlpha(col, 190));
        auxSmall.setTextAlign(Paint.Align.CENTER);
        auxSmall.setShadowLayer(r.height() * 0.015f, 0, 0, Color.BLACK);

        String line1 = s.showDate ? s.dayName : "";
        String line2 = s.showDate ? s.monthDay : "";
        StringBuilder line3 = new StringBuilder();
        if (s.nextAlarm != null) line3.append("\u23F0 ").append(s.nextAlarm);
        if (s.battery >= 0) {
            if (line3.length() > 0) line3.append("     ");
            line3.append(s.charging ? "\u26A1 " : "\u25AE ").append(s.battery).append('%');
        }

        float h = r.height();
        boolean wx = s.weather != null;
        boolean date = line1.length() > 0;
        // date on the left and weather on the right, or whichever one is on, centred
        float colW = wx && date ? r.width() * 0.5f : r.width();
        float dateCx = wx && date ? r.left + colW * 0.5f : r.centerX();
        float wxCx = wx && date ? r.left + colW * 1.5f : r.centerX();

        if (date) {
            fitText(auxBig, line1, colW * 0.8f, h * 0.24f);
            float lineH = auxBig.getTextSize();
            float y = r.top + h * 0.38f;
            c.drawText(line1, dateCx, y, auxBig);
            fitText(auxSmall, line2, colW * 0.8f, h * 0.13f);
            c.drawText(line2, dateCx, y + lineH * 0.15f + auxSmall.getTextSize(), auxSmall);
        }
        if (wx) {
            Weather w = s.weather;
            String temp = w.tempText();
            fitText(auxBig, temp, colW * 0.4f, h * 0.24f);
            float iconS = h * 0.3f;
            float tw = auxBig.measureText(temp);
            float gap = iconS * 0.15f;
            float total = iconS + gap + tw;
            float y = r.top + h * 0.38f;
            float iconCy = y - capHeight(auxBig) / 2f;
            WeatherIcons.draw(c, w.code, w.day, wxCx - total / 2f + iconS / 2f, iconCy, iconS, col);
            auxBig.setTextAlign(Paint.Align.LEFT);
            c.drawText(temp, wxCx - total / 2f + iconS + gap, y, auxBig);
            auxBig.setTextAlign(Paint.Align.CENTER);
            String sub = w.description() + "   " + w.hiLoText();
            fitText(auxSmall, sub, colW * 0.85f, h * 0.08f);
            c.drawText(sub, wxCx, y + h * 0.17f, auxSmall);
        }
        if (line3.length() > 0) {
            String l3 = line3.toString();
            fitText(auxSmall, l3, r.width() * 0.8f, h * 0.09f);
            c.drawText(l3, r.centerX(), r.top + h * 0.86f, auxSmall);
        }
    }

    private final Paint wxBig = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wxSmall = new Paint(Paint.ANTI_ALIAS_FLAG);

    /** Colour of the corner weather badge. */
    protected int weatherColor(ClockState s) {
        return auxColor(s);
    }

    /** Small weather badge in the top-right corner (full-screen layout only). */
    public void drawWeather(Canvas c, RectF full, ClockState s) {
        Weather w = s.weather;
        if (w == null) return;
        int col = weatherColor(s);
        float m = Math.min(full.width(), full.height());
        float iconS = m * 0.075f;
        float margin = m * 0.05f;
        Typeface tf = auxTypeface();
        wxBig.setTypeface(tf);
        wxBig.setColor(col);
        wxBig.setTextAlign(Paint.Align.RIGHT);
        wxBig.setTextSize(iconS * 0.72f);
        wxBig.setShadowLayer(iconS * 0.12f, 0, 0, 0xCC000000);
        wxSmall.setTypeface(tf);
        wxSmall.setColor(withAlpha(col, 200));
        wxSmall.setTextAlign(Paint.Align.RIGHT);
        wxSmall.setTextSize(iconS * 0.26f);
        wxSmall.setShadowLayer(iconS * 0.1f, 0, 0, 0xCC000000);

        String temp = w.tempText();
        float right = full.right - margin;
        float top = full.top + margin;
        float baseline = top + iconS * 0.5f + capHeight(wxBig) / 2f;
        c.drawText(temp, right, baseline, wxBig);
        float tw = wxBig.measureText(temp);
        WeatherIcons.draw(c, w.code, w.day, right - tw - iconS * 0.65f, top + iconS * 0.5f, iconS, col);
        c.drawText(w.description(), right, baseline + iconS * 0.5f, wxSmall);
        c.drawText(w.hiLoText(), right, baseline + iconS * 0.85f, wxSmall);
    }

    // ------------------------------------------------------------------ helpers

    /** Sets the paint's text size so {@code text} fits in maxW x maxH. */
    public static void fitText(Paint p, String text, float maxW, float maxH) {
        p.setTextSize(100f);
        float w = Math.max(1f, p.measureText(text));
        Paint.FontMetrics fm = p.getFontMetrics();
        float capH = Math.max(1f, -fm.ascent * 0.75f);
        float size = Math.min(100f * maxW / w, 100f * maxH / capH);
        p.setTextSize(Math.max(1f, size));
    }

    /** Baseline that vertically centres digits/caps of the paint on {@code cy}. */
    protected float centerBaseline(Paint p, float cy) {
        p.getTextBounds("0", 0, 1, tmpRect);
        return cy - tmpRect.exactCenterY();
    }

    protected float capHeight(Paint p) {
        p.getTextBounds("0", 0, 1, tmpRect);
        return tmpRect.height();
    }

    public static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (Math.max(0, Math.min(255, alpha)) << 24);
    }

    public static int blend(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int ar = Color.red(a), ag = Color.green(a), ab = Color.blue(a), aa = Color.alpha(a);
        return Color.argb(
                (int) (aa + (Color.alpha(b) - aa) * t),
                (int) (ar + (Color.red(b) - ar) * t),
                (int) (ag + (Color.green(b) - ag) * t),
                (int) (ab + (Color.blue(b) - ab) * t));
    }

    public static int hsv(float h, float s, float v) {
        float[] hsv = {((h % 360f) + 360f) % 360f, s, v};
        return Color.HSVToColor(hsv);
    }

    public static Typeface font(String family, int style) {
        Typeface t = Typeface.create(family, style);
        return t != null ? t : Typeface.DEFAULT;
    }

    /** Converts ASCII to full-width characters (ＡＥＳＴＨＥＴＩＣ). */
    public static String fullWidth(String s) {
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == ' ') b.append('　');
            else if (ch > 0x20 && ch < 0x7F) b.append((char) (ch + 0xFEE0));
            else b.append(ch);
        }
        return b.toString();
    }

    /** Cheap deterministic pseudo random in [0,1) for procedural backgrounds. */
    public static float rand(int seed) {
        int x = seed * 0x27d4eb2d;
        x ^= x >>> 15;
        x *= 0x85ebca6b;
        x ^= x >>> 13;
        x *= 0xc2b2ae35;
        x ^= x >>> 16;
        return (x & 0xFFFFFF) / (float) 0x1000000;
    }

    // ------------------------------------------------------------------ text layout

    /**
     * Lays out "HH:MM" with seconds and AM/PM in a small column on the right and the
     * date centred underneath. Used by most text based themes.
     */
    public static final class TimeLayout {
        public String time, sec, ampm, date;
        public float left, baseline, timeW, timeCap;
        public float sideX, secBaseline, ampmBaseline;
        public float dateBaseline, centerX;
        public float top, bottom;

        /**
         * @param heightFrac fraction of the rect height the block may use
         */
        public TimeLayout measure(RectF r, ClockState s, Paint main, Paint small, Paint date,
                                  String time, String sec, String ampm, String dateText,
                                  float heightFrac) {
            this.time = time;
            this.sec = sec;
            this.ampm = ampm;
            this.date = dateText;
            Rect b = new Rect();

            main.setTextSize(100f);
            float mainW = main.measureText(time);
            main.getTextBounds("0", 0, 1, b);
            float cap = b.height();

            boolean side = sec != null || ampm != null;
            float sideW = 0f, smallCap = 0f;
            if (side) {
                small.setTextSize(38f);
                if (sec != null) sideW = small.measureText(sec);
                if (ampm != null) sideW = Math.max(sideW, small.measureText(ampm));
                small.getTextBounds("0", 0, 1, b);
                smallCap = b.height();
            }
            float gap = side ? 12f : 0f;
            float totalW = mainW + gap + sideW;

            float dateRatio = 0.2f;
            float dateGap = 0f, dateCap = 0f;
            if (dateText != null) {
                date.setTextSize(100f * dateRatio);
                date.getTextBounds("0", 0, 1, b);
                dateCap = b.height();
                dateGap = cap * 0.35f;
            }
            float totalH = cap + dateGap + dateCap;

            float scale = Math.min(r.width() * 0.84f / totalW, r.height() * heightFrac / totalH);
            main.setTextSize(100f * scale);
            if (side) small.setTextSize(38f * scale);
            if (dateText != null) {
                date.setTextSize(100f * dateRatio * scale);
                float dw = date.measureText(dateText);
                if (dw > r.width() * 0.84f) {
                    date.setTextSize(date.getTextSize() * r.width() * 0.84f / dw);
                }
            }

            timeW = mainW * scale;
            timeCap = cap * scale;
            float w = totalW * scale;
            float h = totalH * scale;
            left = r.centerX() - w / 2f;
            top = r.centerY() - h / 2f;
            bottom = top + h;
            baseline = top + timeCap;
            sideX = left + timeW + gap * scale;
            secBaseline = baseline;
            ampmBaseline = top + smallCap * scale;
            if (sec == null && ampm != null) ampmBaseline = baseline;
            dateBaseline = baseline + dateGap * scale + dateCap * scale;
            centerX = r.centerX();
            return this;
        }

        public void draw(Canvas c, Paint main, Paint small, Paint date) {
            main.setTextAlign(Paint.Align.LEFT);
            c.drawText(time, left, baseline, main);
            small.setTextAlign(Paint.Align.LEFT);
            if (sec != null) c.drawText(sec, sideX, secBaseline, small);
            if (ampm != null) c.drawText(ampm, sideX, ampmBaseline, small);
            if (this.date != null) {
                date.setTextAlign(Paint.Align.CENTER);
                c.drawText(this.date, centerX, dateBaseline, date);
            }
        }
    }

    /** Convenience: measure with the standard strings from the state. */
    protected TimeLayout layoutStandard(TimeLayout l, RectF r, ClockState s, Paint main,
                                        Paint small, Paint date, float heightFrac) {
        return l.measure(r, s, main, small, date, s.hhmm(),
                s.showSeconds ? s.ss() : null,
                s.use24h ? null : s.ampm(),
                s.dateInClock ? s.dateText : null,
                heightFrac);
    }
}
