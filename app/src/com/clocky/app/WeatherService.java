package com.clocky.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Locale;

/**
 * Fetches current weather from Open-Meteo (free, no API key) for either a city the
 * user picked or the phone's approximate location, and refreshes it periodically.
 */
public class WeatherService {

    public interface Listener {
        void onWeather(Weather w);
    }

    public interface CityCallback {
        void onCity(String name, boolean found);
    }

    private static final long REFRESH_MS = 20 * 60 * 1000;
    private static final long RETRY_MS = 5 * 60 * 1000;

    private final Context ctx;
    private final SharedPreferences prefs;
    private final Listener listener;
    private final Handler main = new Handler(Looper.getMainLooper());
    private boolean running;
    private String status = "";

    private final Runnable refresh = new Runnable() {
        @Override
        public void run() {
            refreshNow();
        }
    };

    public WeatherService(Context ctx, SharedPreferences prefs, Listener listener) {
        this.ctx = ctx.getApplicationContext();
        this.prefs = prefs;
        this.listener = listener;
    }

    public boolean enabled() {
        return prefs.getBoolean("wx_on", true);
    }

    public boolean fahrenheit() {
        String c = Locale.getDefault().getCountry();
        boolean usDefault = "US".equals(c) || "LR".equals(c) || "MM".equals(c);
        return prefs.getBoolean("wx_f", usDefault);
    }

    /** True when using a city the user typed rather than the device location. */
    public boolean hasCity() {
        return prefs.contains("wx_lat") && prefs.getString("wx_city", null) != null;
    }

    public String cityName() {
        return prefs.getString("wx_city", null);
    }

    public String status() {
        return status;
    }

    public Weather cached() {
        Weather w = Weather.deserialize(prefs.getString("wx_cache", null));
        if (w == null || w.fahrenheit != fahrenheit()) return null;
        // stale data is worse than none on a clock you glance at
        if (System.currentTimeMillis() - w.fetched > 3 * 60 * 60 * 1000L) return null;
        return w;
    }

    public void start() {
        running = true;
        Weather w = cached();
        long age = w == null ? Long.MAX_VALUE : System.currentTimeMillis() - w.fetched;
        main.removeCallbacks(refresh);
        if (age > REFRESH_MS) refreshNow();
        else main.postDelayed(refresh, REFRESH_MS - age);
    }

    public void stop() {
        running = false;
        main.removeCallbacks(refresh);
    }

    public void refreshNow() {
        main.removeCallbacks(refresh);
        if (!enabled()) {
            listener.onWeather(null);
            return;
        }
        if (hasCity()) {
            fetch(prefs.getFloat("wx_lat", 0), prefs.getFloat("wx_lon", 0), cityName());
            return;
        }
        Location loc = lastLocation();
        if (loc != null) {
            fetch(loc.getLatitude(), loc.getLongitude(), null);
        } else if (hasLocationPermission()) {
            status = "Finding location…";
            requestSingleLocation();
        } else {
            status = "Set a city";
            schedule(RETRY_MS);
        }
    }

    public boolean hasLocationPermission() {
        return ctx.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private Location lastLocation() {
        if (!hasLocationPermission()) return null;
        try {
            LocationManager lm = (LocationManager) ctx.getSystemService(Context.LOCATION_SERVICE);
            Location best = null;
            for (String p : lm.getProviders(true)) {
                Location l = lm.getLastKnownLocation(p);
                if (l != null && (best == null || l.getTime() > best.getTime())) best = l;
            }
            return best;
        } catch (SecurityException | IllegalArgumentException e) {
            return null;
        }
    }

    @SuppressWarnings("deprecation")
    private void requestSingleLocation() {
        try {
            final LocationManager lm = (LocationManager) ctx.getSystemService(Context.LOCATION_SERVICE);
            String provider = lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
                    ? LocationManager.NETWORK_PROVIDER : LocationManager.GPS_PROVIDER;
            lm.requestSingleUpdate(provider, new LocationListener() {
                @Override
                public void onLocationChanged(Location l) {
                    fetch(l.getLatitude(), l.getLongitude(), null);
                }

                @Override public void onStatusChanged(String p, int s, Bundle b) {}
                @Override public void onProviderEnabled(String p) {}
                @Override public void onProviderDisabled(String p) {}
            }, Looper.getMainLooper());
        } catch (SecurityException | IllegalArgumentException e) {
            status = "Location unavailable";
        }
        schedule(RETRY_MS);
    }

    private void schedule(long ms) {
        main.removeCallbacks(refresh);
        if (running) main.postDelayed(refresh, ms);
    }

    private void fetch(final double lat, final double lon, final String place) {
        final boolean f = fahrenheit();
        new Thread(new Runnable() {
            @Override
            public void run() {
                Weather w = null;
                try {
                    String url = String.format(Locale.US,
                            "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f"
                                    + "&current=temperature_2m,weather_code,is_day"
                                    + "&daily=temperature_2m_max,temperature_2m_min"
                                    + "&temperature_unit=%s&timezone=auto&forecast_days=1",
                            lat, lon, f ? "fahrenheit" : "celsius");
                    w = Weather.parse(get(url), f, place, System.currentTimeMillis());
                } catch (Exception ignored) {
                }
                final Weather result = w;
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        if (result != null) {
                            status = "";
                            prefs.edit().putString("wx_cache", result.serialize()).apply();
                            listener.onWeather(result);
                            schedule(REFRESH_MS);
                        } else {
                            status = "Weather offline";
                            listener.onWeather(cached());
                            schedule(RETRY_MS);
                        }
                    }
                });
            }
        }, "weather").start();
    }

    /** Looks up a city by name and stores it as the weather location. */
    public void setCity(final String query, final CityCallback cb) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                String name = null;
                double lat = 0, lon = 0;
                try {
                    String url = "https://geocoding-api.open-meteo.com/v1/search?count=1&language="
                            + Locale.getDefault().getLanguage() + "&name="
                            + URLEncoder.encode(query.trim(), "UTF-8");
                    JSONArray res = new JSONObject(get(url)).optJSONArray("results");
                    if (res != null && res.length() > 0) {
                        JSONObject r = res.getJSONObject(0);
                        lat = r.getDouble("latitude");
                        lon = r.getDouble("longitude");
                        name = r.getString("name");
                    }
                } catch (Exception ignored) {
                }
                final String found = name;
                final double fLat = lat, fLon = lon;
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        if (found != null) {
                            prefs.edit().putString("wx_city", found)
                                    .putFloat("wx_lat", (float) fLat).putFloat("wx_lon", (float) fLon)
                                    .remove("wx_cache").apply();
                            refreshNow();
                        }
                        cb.onCity(found, found != null);
                    }
                });
            }
        }, "geocode").start();
    }

    /** Switches back to the phone's own location. */
    public void clearCity() {
        prefs.edit().remove("wx_city").remove("wx_lat").remove("wx_lon").remove("wx_cache").apply();
        refreshNow();
    }

    private static String get(String url) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(10000);
        c.setReadTimeout(10000);
        c.setRequestProperty("User-Agent", "Clocky");
        try {
            if (c.getResponseCode() != 200) throw new IOException("HTTP " + c.getResponseCode());
            InputStream in = c.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return out.toString("UTF-8");
        } finally {
            c.disconnect();
        }
    }
}
