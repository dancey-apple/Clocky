package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import com.clocky.app.ClockState;

/** Glowing orange cold-cathode tubes with stacked ghost digits. */
public class NixieTheme extends ClockTheme {

    private static final int GLOW = 0xFFFF7A1A;
    private static final int CORE = 0xFFFFD49A;

    private final Paint glass = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mesh = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ghost = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lit = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint core = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint base = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bg = new Paint();

    public NixieTheme() {
        Typeface tf = font("sans-serif-light", Typeface.NORMAL);
        for (Paint p : new Paint[]{ghost, lit, core}) {
            p.setTypeface(tf);
            p.setTextAlign(Paint.Align.CENTER);
        }
        ghost.setStyle(Paint.Style.STROKE);
        ghost.setColor(0x40795033);
        lit.setColor(GLOW);
        core.setColor(CORE);
        rim.setStyle(Paint.Style.STROKE);
        rim.setColor(0x55FFFFFF);
        mesh.setStyle(Paint.Style.STROKE);
        mesh.setColor(0x22B0A090);
        label.setTypeface(font("serif", Typeface.NORMAL));
        label.setTextAlign(Paint.Align.CENTER);
        label.setLetterSpacing(0.2f);
        label.setColor(0xFFD9A066);
    }

    @Override public String id() { return "nixie"; }
    @Override public String name() { return "Nixie Tube"; }

    @Override
    protected int auxColor(ClockState s) {
        return 0xFFFF9A40;
    }

    @Override
    protected Typeface auxTypeface() {
        return font("serif", Typeface.NORMAL);
    }

    @Override
    public void drawBackground(Canvas c, RectF full, ClockState s) {
        bg.setShader(new RadialGradient(full.centerX(), full.centerY(),
                Math.max(full.width(), full.height()) * 0.7f,
                0xFF1E120A, 0xFF030201, Shader.TileMode.CLAMP));
        c.drawRect(full, bg);
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        int n = s.showSeconds ? 6 : 4;
        float tubeW = 1f, tubeH = 1.75f, tubeGap = 0.12f, sepW = 0.35f;
        int seps = s.showSeconds ? 2 : 1;
        float totalW = n * tubeW + (n - seps - 1) * tubeGap + seps * sepW;
        float baseH = 0.35f;
        float u = Math.min(r.width() * 0.92f / totalW, r.height() * 0.85f / (tubeH + baseH));
        float w = totalW * u;
        float x = r.centerX() - w / 2f;
        float top = r.centerY() - (tubeH + baseH) * u / 2f;

        // wooden/metal base under the tubes
        RectF br = new RectF(x - u * 0.15f, top + tubeH * u - u * 0.05f, x + w + u * 0.15f,
                top + (tubeH + baseH) * u);
        base.setShader(new LinearGradient(0, br.top, 0, br.bottom, 0xFF3B2416, 0xFF140B05,
                Shader.TileMode.CLAMP));
        c.drawRoundRect(br, u * 0.08f, u * 0.08f, base);

        int h = s.displayHour();
        int[] d = s.showSeconds
                ? new int[]{h / 10, h % 10, s.minute / 10, s.minute % 10, s.second / 10, s.second % 10}
                : new int[]{h / 10, h % 10, s.minute / 10, s.minute % 10};
        if (!s.use24h && h < 10) d[0] = -1;

        for (int i = 0; i < n; i++) {
            drawTube(c, new RectF(x, top, x + tubeW * u, top + tubeH * u), d[i], u);
            x += tubeW * u;
            boolean sepNext = i == 1 || (i == 3 && s.showSeconds);
            if (sepNext) {
                drawSeparator(c, x + sepW * u / 2f, top + tubeH * u / 2f, u, s);
                x += sepW * u;
            } else if (i < n - 1) {
                x += tubeGap * u;
            }
        }

        String info = s.dateInClock ? s.dateText.toUpperCase() : "";
        if (!s.use24h) info = info.length() > 0 ? info + "   •   " + s.ampm() : s.ampm();
        if (info.length() > 0) {
            fitText(label, info, br.width() * 0.85f, baseH * u * 0.38f);
            c.drawText(info, br.centerX(), centerBaseline(label, br.centerY() + u * 0.02f), label);
        }
    }

    private void drawTube(Canvas c, RectF t, int digit, float u) {
        float rad = t.width() * 0.45f;
        glass.setShader(new LinearGradient(t.left, 0, t.right, 0,
                new int[]{0x30FFFFFF, 0x10FFFFFF, 0x08FFFFFF, 0x22FFFFFF}, null, Shader.TileMode.CLAMP));
        c.drawRoundRect(t, rad, rad, glass);

        // honeycomb-ish anode mesh
        mesh.setStrokeWidth(Math.max(1f, u * 0.006f));
        c.save();
        c.clipRect(t.left + u * 0.1f, t.top + u * 0.2f, t.right - u * 0.1f, t.bottom - u * 0.1f);
        float step = u * 0.07f;
        for (float k = -t.height(); k < t.width() + t.height(); k += step) {
            c.drawLine(t.left + k, t.top, t.left + k - t.height() * 0.5f, t.bottom, mesh);
            c.drawLine(t.left + k, t.top, t.left + k + t.height() * 0.5f, t.bottom, mesh);
        }
        c.restore();

        // all cathodes stacked: ghosts
        float size = t.height() * 0.62f;
        ghost.setTextSize(size);
        ghost.setStrokeWidth(Math.max(1f, u * 0.008f));
        lit.setTextSize(size);
        core.setTextSize(size);
        float by = centerBaseline(lit, t.centerY() + u * 0.04f);
        for (int g = 0; g < 10; g++) {
            c.drawText(String.valueOf(g), t.centerX(), by, ghost);
        }
        if (digit >= 0) {
            String ds = String.valueOf(digit);
            lit.setShadowLayer(u * 0.22f, 0, 0, GLOW);
            c.drawText(ds, t.centerX(), by, lit);
            lit.setShadowLayer(u * 0.07f, 0, 0, 0xFFFFA040);
            c.drawText(ds, t.centerX(), by, lit);
            core.setStyle(Paint.Style.STROKE);
            core.setStrokeWidth(Math.max(1f, u * 0.01f));
            c.drawText(ds, t.centerX(), by, core);
        }

        rim.setStrokeWidth(Math.max(1f, u * 0.012f));
        c.drawRoundRect(t, rad, rad, rim);
        // highlight streak on the glass
        glass.setShader(null);
        glass.setColor(0x26FFFFFF);
        c.drawRoundRect(new RectF(t.left + t.width() * 0.12f, t.top + t.height() * 0.1f,
                t.left + t.width() * 0.2f, t.bottom - t.height() * 0.25f), u * 0.04f, u * 0.04f, glass);
    }

    private void drawSeparator(Canvas c, float cx, float cy, float u, ClockState s) {
        boolean on = s.millis < 500 || !s.showSeconds;
        dot.setColor(on ? GLOW : 0x40795033);
        dot.setShadowLayer(on ? u * 0.1f : 0f, 0, 0, GLOW);
        float rr = u * 0.06f;
        c.drawCircle(cx, cy - u * 0.3f, rr, dot);
        c.drawCircle(cx, cy + u * 0.3f, rr, dot);
    }
}
