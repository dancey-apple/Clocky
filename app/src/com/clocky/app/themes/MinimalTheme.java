package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;

import com.clocky.app.ClockState;

/** Big, thin, quiet digits. Easy on the eyes at night. */
public class MinimalTheme extends ClockTheme {

    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TimeLayout layout = new TimeLayout();

    public MinimalTheme() {
        main.setTypeface(font("sans-serif-thin", Typeface.NORMAL));
        main.setFontFeatureSettings("tnum");
        small.setTypeface(font("sans-serif-light", Typeface.NORMAL));
        small.setFontFeatureSettings("tnum");
        date.setTypeface(font("sans-serif-light", Typeface.NORMAL));
        date.setLetterSpacing(0.2f);
    }

    @Override public String id() { return "minimal"; }
    @Override public String name() { return "Minimal"; }
    @Override public boolean supportsColor() { return true; }
    @Override public int defaultColorIndex() { return 4; }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        layout.measure(r, s, main, small, date, s.hhmm(),
                s.showSeconds ? s.ss() : null,
                s.use24h ? null : s.ampm().toLowerCase(),
                s.dateInClock ? s.dateText.toUpperCase() : null, 0.7f);
        main.setColor(s.color);
        small.setColor(withAlpha(s.color, 150));
        date.setColor(withAlpha(s.color, 170));
        layout.draw(c, main, small, date);
    }
}
