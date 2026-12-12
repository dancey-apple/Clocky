package com.clocky.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.clocky.app.themes.ClockTheme;
import com.clocky.app.themes.Themes;

public class ClockActivity extends Activity implements FoldDetector.Listener, WeatherService.Listener {

    private static final String[] BRIGHT_LABELS = {"System", "60%", "35%", "15%", "Night"};
    private static final float[] BRIGHT_WINDOW = {-1f, 0.6f, 0.35f, 0.15f, 0.01f};
    private static final float[] BRIGHT_DIM = {0f, 0f, 0f, 0.15f, 0.5f};
    private static final String[] FOLD_LABELS = {"Auto", "Split", "Full"};
    private static final String[] ROTATE_LABELS = {"Auto", "Landscape", "Portrait"};

    private static final long PANEL_TIMEOUT = 6000;

    private SharedPreferences prefs;
    private ClockTheme[] themes;
    private int themeIndex;
    private int brightness;
    private int lastBrightness;
    private int foldMode;
    private int rotate;

    private ClockView clock;
    private FoldDetector fold;
    private LinearLayout panel;
    private TextView themeName, colorChip, hourChip, secChip, dateChip, brightChip, foldChip, rotateChip;
    private TextView wxChip, unitChip, placeChip;
    private WeatherService weather;

    private final Runnable hidePanel = new Runnable() {
        @Override
        public void run() {
            setPanelVisible(false);
        }
    };

    private final BroadcastReceiver timeReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            clock.refreshFormats();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("clocky", MODE_PRIVATE);
        themes = Themes.all();
        weather = new WeatherService(this, prefs, this);

        Window w = getWindow();
        w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        allowDrawingIntoCutout(w);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        clock = new ClockView(this);
        root.addView(clock, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        panel = buildPanel();
        FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        plp.bottomMargin = dp(28);
        plp.leftMargin = dp(12);
        plp.rightMargin = dp(12);
        root.addView(panel, plp);
        setContentView(root);

        final GestureDetector gestures = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }

            @Override
            public boolean onSingleTapConfirmed(MotionEvent e) {
                setPanelVisible(panel.getVisibility() != View.VISIBLE);
                return true;
            }

            @Override
            public boolean onDoubleTap(MotionEvent e) {
                toggleNight();
                return true;
            }

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float vx, float vy) {
                if (Math.abs(vx) > Math.abs(vy) * 1.5f && Math.abs(vx) > dp(300)) {
                    selectTheme(themeIndex + (vx < 0 ? 1 : -1));
                    setPanelVisible(true);
                    return true;
                }
                return false;
            }
        });
        clock.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                return gestures.onTouchEvent(event);
            }
        });
        root.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                updateSplit();
            }
        });

        fold = new FoldDetector(this, this);
        loadPrefs();
        setPanelVisible(false);
    }

    // ------------------------------------------------------------------ lifecycle

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemUi();
        fold.start();
        clock.setRunning(true);
        clock.setWeather(weather.enabled() ? weather.cached() : null);
        if (weather.enabled() && !weather.hasCity() && !weather.hasLocationPermission()
                && !prefs.getBoolean("asked_location", false)) {
            prefs.edit().putBoolean("asked_location", true).apply();
            requestPermissions(new String[]{android.Manifest.permission.ACCESS_COARSE_LOCATION}, 1);
        }
        weather.start();
        updateWeatherChips();
        IntentFilter f = new IntentFilter();
        f.addAction(Intent.ACTION_TIME_CHANGED);
        f.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        f.addAction(Intent.ACTION_DATE_CHANGED);
        f.addAction(Intent.ACTION_LOCALE_CHANGED);
        registerReceiver(timeReceiver, f);
        clock.refreshFormats();
    }

    @Override
    protected void onPause() {
        super.onPause();
        fold.stop();
        clock.setRunning(false);
        weather.stop();
        try {
            unregisterReceiver(timeReceiver);
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemUi();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        weather.refreshNow();
        updateWeatherChips();
    }

    @Override
    public void onWeather(Weather w) {
        clock.setWeather(weather.enabled() ? w : null);
        updateWeatherChips();
    }

    @Override
    public void onFoldChanged(boolean halfOpen, float angle) {
        updateSplit();
    }

    // ------------------------------------------------------------------ state

    private void loadPrefs() {
        String id = prefs.getString("theme", themes[0].id());
        themeIndex = 0;
        for (int i = 0; i < themes.length; i++) {
            if (themes[i].id().equals(id)) themeIndex = i;
        }
        brightness = prefs.getInt("brightness", 0);
        lastBrightness = prefs.getInt("lastBrightness", 0);
        foldMode = prefs.getInt("fold", 0);
        rotate = prefs.getInt("rotate", 0);
        applyTheme();
        applyOptions();
        applyBrightness();
        applyRotation();
        updateSplit();
    }

    private ClockTheme theme() {
        return themes[themeIndex];
    }

    private int colorIndex(ClockTheme t) {
        int idx = prefs.getInt("color_" + t.id(), t.defaultColorIndex());
        return Math.max(0, Math.min(ClockTheme.COLORS.length - 1, idx));
    }

    private void selectTheme(int index) {
        int n = themes.length;
        themeIndex = ((index % n) + n) % n;
        prefs.edit().putString("theme", theme().id()).apply();
        applyTheme();
    }

    private void applyTheme() {
        ClockTheme t = theme();
        clock.setTheme(t);
        int ci = colorIndex(t);
        clock.setColor(ClockTheme.COLORS[ci]);
        themeName.setText(t.name() + "  (" + (themeIndex + 1) + "/" + themes.length + ")");
        colorChip.setVisibility(t.supportsColor() ? View.VISIBLE : View.GONE);
        colorChip.setText("●  " + ClockTheme.COLOR_NAMES[ci]);
        colorChip.setTextColor(ClockTheme.COLORS[ci]);
    }

    private boolean use24h() {
        return prefs.getBoolean("use24h", DateFormat.is24HourFormat(this));
    }

    private void applyOptions() {
        boolean h24 = use24h();
        boolean sec = prefs.getBoolean("seconds", true);
        boolean date = prefs.getBoolean("date", true);
        clock.setOptions(h24, sec, date);
        clock.refreshInfo();
        hourChip.setText(h24 ? "24-hour" : "12-hour");
        secChip.setText("Seconds: " + (sec ? "On" : "Off"));
        dateChip.setText("Date: " + (date ? "On" : "Off"));
        foldChip.setText("Fold: " + FOLD_LABELS[foldMode]);
        rotateChip.setText("Rotate: " + ROTATE_LABELS[rotate]);
    }

    private void applyBrightness() {
        WindowManager.LayoutParams lp = getWindow().getAttributes();
        lp.screenBrightness = BRIGHT_WINDOW[brightness];
        getWindow().setAttributes(lp);
        clock.setDim(BRIGHT_DIM[brightness]);
        brightChip.setText("Brightness: " + BRIGHT_LABELS[brightness]);
    }

    private void toggleNight() {
        int night = BRIGHT_LABELS.length - 1;
        if (brightness == night) {
            brightness = lastBrightness == night ? 0 : lastBrightness;
        } else {
            lastBrightness = brightness;
            brightness = night;
        }
        prefs.edit().putInt("brightness", brightness).putInt("lastBrightness", lastBrightness).apply();
        applyBrightness();
    }

    private void applyRotation() {
        int o;
        switch (rotate) {
            case 1: o = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE; break;
            case 2: o = ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT; break;
            default: o = ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR; break;
        }
        setRequestedOrientation(o);
    }

    /**
     * Split the screen at the fold when the phone is half open in "laptop" posture
     * (hinge horizontal, i.e. the window is wider than tall), or when forced.
     */
    private void updateSplit() {
        boolean split;
        if (foldMode == 1) split = true;
        else if (foldMode == 2) split = false;
        else split = fold.isHalfOpen() && clock.getWidth() > clock.getHeight();
        clock.setSplit(split);
    }

    // ------------------------------------------------------------------ UI

    private LinearLayout buildPanel() {
        LinearLayout p = new LinearLayout(this);
        p.setOrientation(LinearLayout.VERTICAL);
        p.setGravity(Gravity.CENTER_HORIZONTAL);
        p.setPadding(dp(14), dp(10), dp(14), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xE6101016);
        bg.setCornerRadius(dp(22));
        bg.setStroke(dp(1), 0x33FFFFFF);
        p.setBackground(bg);
        p.setClickable(true); // swallow taps so they don't toggle the panel

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView prev = arrow("◀");
        prev.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectTheme(themeIndex - 1);
                poke();
            }
        });
        TextView next = arrow("▶");
        next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectTheme(themeIndex + 1);
                poke();
            }
        });
        themeName = new TextView(this);
        themeName.setTextColor(Color.WHITE);
        themeName.setTextSize(19);
        themeName.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        themeName.setGravity(Gravity.CENTER);
        themeName.setPadding(dp(12), dp(6), dp(12), dp(6));
        themeName.setMinWidth(dp(200));
        themeName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showThemePicker();
            }
        });
        row.addView(prev);
        row.addView(themeName);
        row.addView(next);
        p.addView(row);

        LinearLayout chips = new LinearLayout(this);
        chips.setPadding(0, dp(8), 0, dp(4));
        colorChip = chip(chips, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ClockTheme t = theme();
                int ci = (colorIndex(t) + 1) % ClockTheme.COLORS.length;
                prefs.edit().putInt("color_" + t.id(), ci).apply();
                applyTheme();
                poke();
            }
        });
        hourChip = chip(chips, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs.edit().putBoolean("use24h", !use24h()).apply();
                applyOptions();
                poke();
            }
        });
        secChip = chip(chips, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs.edit().putBoolean("seconds", !prefs.getBoolean("seconds", true)).apply();
                applyOptions();
                poke();
            }
        });
        dateChip = chip(chips, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs.edit().putBoolean("date", !prefs.getBoolean("date", true)).apply();
                applyOptions();
                poke();
            }
        });
        brightChip = chip(chips, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                brightness = (brightness + 1) % BRIGHT_LABELS.length;
                prefs.edit().putInt("brightness", brightness).apply();
                applyBrightness();
                poke();
            }
        });
        foldChip = chip(chips, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                foldMode = (foldMode + 1) % FOLD_LABELS.length;
                prefs.edit().putInt("fold", foldMode).apply();
                applyOptions();
                updateSplit();
                poke();
            }
        });
        rotateChip = chip(chips, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rotate = (rotate + 1) % ROTATE_LABELS.length;
                prefs.edit().putInt("rotate", rotate).apply();
                applyOptions();
                applyRotation();
                poke();
            }
        });
        wxChip = chip(chips, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean on = !weather.enabled();
                prefs.edit().putBoolean("wx_on", on).apply();
                if (on && !weather.hasCity() && !weather.hasLocationPermission()) {
                    requestPermissions(new String[]{android.Manifest.permission.ACCESS_COARSE_LOCATION}, 1);
                }
                weather.refreshNow();
                updateWeatherChips();
                poke();
            }
        });
        unitChip = chip(chips, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs.edit().putBoolean("wx_f", !weather.fahrenheit()).remove("wx_cache").apply();
                clock.setWeather(null);
                weather.refreshNow();
                updateWeatherChips();
                poke();
            }
        });
        placeChip = chip(chips, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCityDialog();
            }
        });
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.addView(chips);
        p.addView(scroll);

        TextView hint = new TextView(this);
        hint.setText("Swipe to change theme  •  Double-tap for night mode");
        hint.setTextColor(0x88FFFFFF);
        hint.setTextSize(12);
        hint.setPadding(0, dp(4), 0, 0);
        p.addView(hint);
        return p;
    }

    private void updateWeatherChips() {
        if (wxChip == null) return;
        boolean on = weather.enabled();
        String st = weather.status();
        wxChip.setText("Weather: " + (on ? (st.length() > 0 ? st : "On") : "Off"));
        unitChip.setText(weather.fahrenheit() ? "\u00B0F" : "\u00B0C");
        unitChip.setVisibility(on ? View.VISIBLE : View.GONE);
        placeChip.setText("\u2316  " + (weather.hasCity() ? weather.cityName() : "My location"));
        placeChip.setVisibility(on ? View.VISIBLE : View.GONE);
    }

    private void showCityDialog() {
        panel.removeCallbacks(hidePanel);
        final EditText input = new EditText(this);
        input.setHint("City, e.g. Austin");
        input.setSingleLine(true);
        if (weather.hasCity()) input.setText(weather.cityName());
        FrameLayout box = new FrameLayout(this);
        box.setPadding(dp(20), dp(8), dp(20), 0);
        box.addView(input);
        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle("Weather location")
                .setView(box)
                .setPositiveButton("Set city", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        String q = input.getText().toString();
                        if (q.trim().isEmpty()) return;
                        weather.setCity(q, new WeatherService.CityCallback() {
                            @Override
                            public void onCity(String name, boolean found) {
                                Toast.makeText(ClockActivity.this,
                                        found ? "Weather for " + name : "Couldn't find that city",
                                        Toast.LENGTH_SHORT).show();
                                updateWeatherChips();
                            }
                        });
                    }
                })
                .setNeutralButton("Use my location", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        if (!weather.hasLocationPermission()) {
                            requestPermissions(new String[]{android.Manifest.permission.ACCESS_COARSE_LOCATION}, 1);
                        }
                        weather.clearCity();
                        updateWeatherChips();
                    }
                })
                .setNegativeButton("Cancel", null)
                .setOnDismissListener(new DialogInterface.OnDismissListener() {
                    @Override
                    public void onDismiss(DialogInterface dialog) {
                        hideSystemUi();
                        poke();
                    }
                })
                .show();
    }

    private TextView arrow(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(Color.WHITE);
        t.setTextSize(20);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(14), dp(8), dp(14), dp(8));
        t.setBackground(chipBg());
        return t;
    }

    private TextView chip(LinearLayout parent, View.OnClickListener l) {
        TextView t = new TextView(this);
        t.setTextColor(Color.WHITE);
        t.setTextSize(14);
        t.setSingleLine(true);
        t.setPadding(dp(14), dp(8), dp(14), dp(8));
        t.setBackground(chipBg());
        t.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(4), 0, dp(4), 0);
        parent.addView(t, lp);
        return t;
    }

    private GradientDrawable chipBg() {
        GradientDrawable d = new GradientDrawable();
        d.setColor(0x22FFFFFF);
        d.setCornerRadius(dp(18));
        d.setStroke(dp(1), 0x44FFFFFF);
        return d;
    }

    private void showThemePicker() {
        String[] names = new String[themes.length];
        for (int i = 0; i < themes.length; i++) names[i] = themes[i].name();
        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle("Choose a theme")
                .setSingleChoiceItems(names, themeIndex, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        selectTheme(which);
                        dialog.dismiss();
                        poke();
                    }
                })
                .setOnDismissListener(new DialogInterface.OnDismissListener() {
                    @Override
                    public void onDismiss(DialogInterface dialog) {
                        hideSystemUi();
                    }
                })
                .show();
        panel.removeCallbacks(hidePanel);
    }

    private void setPanelVisible(boolean visible) {
        panel.removeCallbacks(hidePanel);
        if (visible) {
            panel.setVisibility(View.VISIBLE);
            panel.setAlpha(0f);
            panel.animate().alpha(1f).setDuration(180).setListener(null).start();
            panel.postDelayed(hidePanel, PANEL_TIMEOUT);
        } else if (panel.getVisibility() == View.VISIBLE && panel.getAlpha() > 0f) {
            panel.animate().alpha(0f).setDuration(250).withEndAction(new Runnable() {
                @Override
                public void run() {
                    panel.setVisibility(View.GONE);
                }
            }).start();
        } else {
            panel.setVisibility(View.GONE);
        }
        hideSystemUi();
    }

    /** Keeps the panel open while the user is interacting with it. */
    private void poke() {
        panel.removeCallbacks(hidePanel);
        panel.postDelayed(hidePanel, PANEL_TIMEOUT);
    }

    @SuppressWarnings("deprecation")
    private void hideSystemUi() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
    }

    /** layoutInDisplayCutoutMode = ALWAYS (API 30); set reflectively since we compile against an older SDK. */
    private static void allowDrawingIntoCutout(Window w) {
        try {
            WindowManager.LayoutParams lp = w.getAttributes();
            java.lang.reflect.Field f = WindowManager.LayoutParams.class.getField("layoutInDisplayCutoutMode");
            f.setInt(lp, 3);
            w.setAttributes(lp);
        } catch (Exception ignored) {
        }
    }

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
