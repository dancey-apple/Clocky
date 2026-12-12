package com.clocky.app;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Immutable snapshot of current conditions from Open-Meteo. */
public final class Weather {
    public final int temp;
    public final int high;
    public final int low;
    /** WMO weather interpretation code. */
    public final int code;
    public final boolean day;
    public final boolean fahrenheit;
    public final String place;
    public final long fetched;

    public Weather(int temp, int high, int low, int code, boolean day, boolean fahrenheit,
                   String place, long fetched) {
        this.temp = temp;
        this.high = high;
        this.low = low;
        this.code = code;
        this.day = day;
        this.fahrenheit = fahrenheit;
        this.place = place;
        this.fetched = fetched;
    }

    /** "72°" */
    public String tempText() {
        return temp + "°";
    }

    /** "H 75°  L 58°" */
    public String hiLoText() {
        return "H " + high + "°  L " + low + "°";
    }

    public String description() {
        return describe(code);
    }

    public static String describe(int code) {
        switch (code) {
            case 0: return "Clear";
            case 1: return "Mostly clear";
            case 2: return "Partly cloudy";
            case 3: return "Cloudy";
            case 45: case 48: return "Fog";
            case 51: case 53: case 55: return "Drizzle";
            case 56: case 57: return "Freezing drizzle";
            case 61: case 63: return "Rain";
            case 65: return "Heavy rain";
            case 66: case 67: return "Freezing rain";
            case 71: case 73: return "Snow";
            case 75: return "Heavy snow";
            case 77: return "Snow grains";
            case 80: case 81: return "Showers";
            case 82: return "Heavy showers";
            case 85: case 86: return "Snow showers";
            case 95: return "Thunderstorm";
            case 96: case 99: return "Thunder & hail";
            default: return "";
        }
    }

    /** Parses an Open-Meteo /v1/forecast response (current + daily). */
    public static Weather parse(String json, boolean fahrenheit, String place, long now)
            throws JSONException {
        JSONObject o = new JSONObject(json);
        JSONObject cur = o.getJSONObject("current");
        JSONObject daily = o.getJSONObject("daily");
        JSONArray max = daily.getJSONArray("temperature_2m_max");
        JSONArray min = daily.getJSONArray("temperature_2m_min");
        return new Weather(
                (int) Math.round(cur.getDouble("temperature_2m")),
                (int) Math.round(max.getDouble(0)),
                (int) Math.round(min.getDouble(0)),
                cur.getInt("weather_code"),
                cur.optInt("is_day", 1) == 1,
                fahrenheit, place, now);
    }

    public String serialize() {
        return temp + "|" + high + "|" + low + "|" + code + "|" + (day ? 1 : 0) + "|"
                + (fahrenheit ? 1 : 0) + "|" + fetched + "|" + (place == null ? "" : place);
    }

    public static Weather deserialize(String s) {
        if (s == null) return null;
        try {
            String[] p = s.split("\\|", 8);
            return new Weather(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]),
                    Integer.parseInt(p[3]), "1".equals(p[4]), "1".equals(p[5]), p[7],
                    Long.parseLong(p[6]));
        } catch (RuntimeException e) {
            return null;
        }
    }
}
