package com.clocky.app;

import java.util.Calendar;

/** Snapshot of everything a theme needs to draw one frame. */
public final class ClockState {
    public int hour24;
    public int hour12;
    public int minute;
    public int second;
    public int millis;
    public boolean pm;

    public int dayOfWeek;   // Calendar.SUNDAY..SATURDAY
    public int dayOfMonth;
    public int dayOfYear;
    public int weekOfYear;
    public int month;       // 0-based
    public int year;

    public boolean use24h;
    public boolean showSeconds;
    public boolean showDate;
    /** True when the date should be drawn under the time inside the clock rect. */
    public boolean dateInClock;
    /** True when the screen is split at the fold (clock on top, info below). */
    public boolean split;

    /** Wall-clock time in ms. */
    public long now;
    /** Monotonic time in ms, for animations. */
    public long anim;

    /** User-selected accent colour for themes that support it. */
    public int color;

    public String dateText = "";      // "Friday, October 23"
    public String dayName = "";       // "Friday"
    public String shortDate = "";     // "Oct 23"
    public String monthDay = "";      // "October 23"
    public int battery = -1;
    public boolean charging;
    public String nextAlarm;          // null if no alarm is set

    /** Current weather, or null when unavailable / turned off. */
    public Weather weather;

    /** Display density, so themes can size hairlines sensibly. */
    public float density = 1f;

    void set(Calendar c, long now, long anim) {
        this.now = now;
        this.anim = anim;
        hour24 = c.get(Calendar.HOUR_OF_DAY);
        hour12 = hour24 % 12 == 0 ? 12 : hour24 % 12;
        pm = hour24 >= 12;
        minute = c.get(Calendar.MINUTE);
        second = c.get(Calendar.SECOND);
        millis = c.get(Calendar.MILLISECOND);
        dayOfWeek = c.get(Calendar.DAY_OF_WEEK);
        dayOfMonth = c.get(Calendar.DAY_OF_MONTH);
        dayOfYear = c.get(Calendar.DAY_OF_YEAR);
        weekOfYear = c.get(Calendar.WEEK_OF_YEAR);
        month = c.get(Calendar.MONTH);
        year = c.get(Calendar.YEAR);
    }

    /** Hour as displayed: 24h zero padded, 12h without leading zero. */
    public int displayHour() {
        return use24h ? hour24 : hour12;
    }

    public String hh() {
        int h = displayHour();
        return use24h ? two(h) : String.valueOf(h);
    }

    /** Hour always padded to two digits (for fixed-width layouts). */
    public String hhPadded() {
        return two(displayHour());
    }

    public String mm() {
        return two(minute);
    }

    public String ss() {
        return two(second);
    }

    public String ampm() {
        return pm ? "PM" : "AM";
    }

    /** "12:34" (no seconds). */
    public String hhmm() {
        return hh() + ":" + mm();
    }

    /** Seconds as a fraction, for smooth hands and arcs. */
    public float secondsF() {
        return second + millis / 1000f;
    }

    public static String two(int v) {
        return v < 10 ? "0" + v : String.valueOf(v);
    }
}
