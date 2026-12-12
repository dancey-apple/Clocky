package com.clocky.app;

import android.app.AlarmManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.os.BatteryManager;
import android.os.SystemClock;
import android.text.format.DateFormat;
import android.view.View;

import com.clocky.app.themes.ClockTheme;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Full-screen view that renders the selected theme and keeps itself ticking. */
public class ClockView extends View {

    private final ClockState state = new ClockState();
    private final Calendar cal = Calendar.getInstance();
    private final RectF full = new RectF();
    private final RectF clockRect = new RectF();
    private final RectF auxRect = new RectF();

    private ClockTheme theme;
    private boolean running;
    private boolean split;
    /** 0..1, how much to darken the picture (night mode). */
    private float dim;
    private int lastInfoMinute = -1;
    private int lastDay = -1;

    private SimpleDateFormat fullDate, dayName, shortDate, monthDay;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            invalidate();
        }
    };

    public ClockView(Context ctx) {
        super(ctx);
        state.density = getResources().getDisplayMetrics().density;
        buildFormats();
    }

    private void buildFormats() {
        Locale l = Locale.getDefault();
        fullDate = new SimpleDateFormat(DateFormat.getBestDateTimePattern(l, "EEEEMMMMd"), l);
        dayName = new SimpleDateFormat("EEEE", l);
        shortDate = new SimpleDateFormat(DateFormat.getBestDateTimePattern(l, "MMMd"), l);
        monthDay = new SimpleDateFormat(DateFormat.getBestDateTimePattern(l, "MMMMdyyyy"), l);
    }

    public void setTheme(ClockTheme t) {
        theme = t;
        invalidate();
    }

    public void setColor(int color) {
        state.color = color;
        invalidate();
    }

    public void setOptions(boolean use24h, boolean seconds, boolean date) {
        state.use24h = use24h;
        state.showSeconds = seconds;
        state.showDate = date;
        invalidate();
    }

    public void setSplit(boolean split) {
        if (this.split != split) {
            this.split = split;
            invalidate();
        }
    }

    public boolean isSplit() {
        return split;
    }

    public void setWeather(Weather w) {
        state.weather = w;
        invalidate();
    }

    public void setDim(float dim) {
        this.dim = dim;
        invalidate();
    }

    public void setRunning(boolean running) {
        this.running = running;
        removeCallbacks(ticker);
        if (running) {
            lastInfoMinute = -1; // refresh battery/alarm on resume
            invalidate();
        }
    }

    /** Called when the locale or time zone may have changed. */
    public void refreshFormats() {
        cal.setTimeZone(java.util.TimeZone.getDefault());
        buildFormats();
        lastDay = -1;
        lastInfoMinute = -1;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        if (theme == null) return;
        long now = System.currentTimeMillis();
        cal.setTimeInMillis(now);
        state.set(cal, now, SystemClock.uptimeMillis());
        updateTexts(now);

        full.set(0, 0, getWidth(), getHeight());
        state.split = split;
        state.dateInClock = state.showDate && !split;
        if (split) {
            float mid = getHeight() / 2f;
            clockRect.set(0, 0, getWidth(), mid);
            auxRect.set(0, mid, getWidth(), getHeight());
        } else {
            clockRect.set(full);
            // leave a strip for the weather badge so it never sits on the digits
            if (state.weather != null) clockRect.top += Math.min(getWidth(), getHeight()) * 0.13f;
        }

        theme.drawBackground(c, full, state);

        // OLED burn-in protection: drift the foreground a few pixels each minute
        float shift = Math.min(getWidth(), getHeight()) * 0.012f;
        int minuteOfDay = state.hour24 * 60 + state.minute;
        float dx = (float) Math.sin(minuteOfDay * 1.7) * shift;
        float dy = (float) Math.cos(minuteOfDay * 1.3) * shift;
        c.save();
        c.translate(dx, dy);
        theme.drawClock(c, clockRect, state);
        if (split) theme.drawAux(c, auxRect, state);
        else theme.drawWeather(c, full, state);
        c.restore();

        if (dim > 0f) c.drawColor(((int) (dim * 255) << 24));

        if (running) {
            long delay;
            if (theme.animated(state)) {
                delay = 33; // ~30 fps is plenty for a clock and kinder to the battery
            } else {
                delay = 500 - (now % 500) + 5;
            }
            removeCallbacks(ticker);
            postDelayed(ticker, delay);
        }
    }

    private void updateTexts(long now) {
        int day = state.year * 1000 + state.dayOfYear;
        if (day != lastDay) {
            lastDay = day;
            Date d = new Date(now);
            state.dateText = fullDate.format(d);
            state.dayName = dayName.format(d);
            state.shortDate = shortDate.format(d);
            state.monthDay = monthDay.format(d);
        }
        int minute = state.hour24 * 60 + state.minute;
        if (minute != lastInfoMinute) {
            lastInfoMinute = minute;
            readBattery();
            readAlarm();
        }
    }

    private void readBattery() {
        try {
            Intent b = getContext().registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (b == null) return;
            int level = b.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = b.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            int status = b.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            state.battery = level >= 0 && scale > 0 ? Math.round(level * 100f / scale) : -1;
            state.charging = status == BatteryManager.BATTERY_STATUS_CHARGING
                    || status == BatteryManager.BATTERY_STATUS_FULL;
        } catch (RuntimeException ignored) {
            state.battery = -1;
        }
    }

    private void readAlarm() {
        try {
            AlarmManager am = (AlarmManager) getContext().getSystemService(Context.ALARM_SERVICE);
            AlarmManager.AlarmClockInfo info = am != null ? am.getNextAlarmClock() : null;
            if (info == null) {
                state.nextAlarm = null;
                return;
            }
            Calendar a = Calendar.getInstance();
            a.setTimeInMillis(info.getTriggerTime());
            String pattern = state.use24h ? "EEE HH:mm" : "EEE h:mm a";
            state.nextAlarm = new SimpleDateFormat(pattern, Locale.getDefault()).format(a.getTime());
        } catch (RuntimeException ignored) {
            state.nextAlarm = null;
        }
    }

    /** Forces the alarm text to be rebuilt (e.g. after the 12/24h setting changed). */
    public void refreshInfo() {
        lastInfoMinute = -1;
        invalidate();
    }
}
