package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import com.clocky.app.ClockState;

/** Pastel Ｖ Ａ Ｐ Ｏ Ｒ: checkerboard floor, retro OS window, full-width text. */
public class VaporwaveTheme extends ClockTheme {

    private static final int PINK = 0xFFFF71CE;
    private static final int CYAN = 0xFF01CDFE;
    private static final int PURPLE = 0xFFB967FF;

    private final Paint sky = new Paint();
    private final Paint sun = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tileA = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tileB = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint win = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint titleText = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint deco = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TimeLayout layout = new TimeLayout();

    public VaporwaveTheme() {
        Typeface tf = font("sans-serif", Typeface.BOLD);
        main.setTypeface(tf);
        small.setTypeface(tf);
        date.setTypeface(font("sans-serif", Typeface.NORMAL));
        titleText.setTypeface(font("sans-serif", Typeface.BOLD));
        deco.setTypeface(font("sans-serif", Typeface.BOLD));
        tileA.setColor(0xFFFF9DE6);
        tileB.setColor(0xFF2B1055);
    }

    @Override public String id() { return "vaporwave"; }
    @Override public String name() { return "Vaporwave"; }
    @Override public boolean animated(ClockState s) { return true; }

    @Override
    protected int auxColor(ClockState s) {
        return 0xFFFFFFFF;
    }

    @Override
    public void drawAux(Canvas c, RectF r, ClockState s) {
        // darken the floor a little so the info is readable
        win.setShader(null);
        win.setColor(0x66000000);
        c.drawRect(r, win);
        super.drawAux(c, r, s);
    }

    @Override
    public void drawBackground(Canvas c, RectF f, ClockState s) {
        float horizon = f.top + f.height() * (s.split ? 0.5f : 0.62f);
        float t = s.anim / 1000f;
        sky.setShader(new LinearGradient(0, f.top, 0, horizon,
                new int[]{0xFF2D1B69, 0xFF7A4FC4, 0xFFE58FD9, 0xFFFFC3E8},
                new float[]{0f, 0.4f, 0.8f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(f.left, f.top, f.right, horizon, sky);

        float sr = Math.min(f.width(), f.height()) * 0.2f;
        sun.setShader(new LinearGradient(0, horizon - sr * 1.6f, 0, horizon,
                0xFFFFF3B0, 0xFFFF71CE, Shader.TileMode.CLAMP));
        c.save();
        c.clipRect(f.left, f.top, f.right, horizon);
        c.drawCircle(f.centerX(), horizon - sr * 0.4f, sr, sun);
        c.restore();

        // checkerboard floor in perspective
        c.drawRect(f.left, horizon, f.right, f.bottom, tileB);
        float depth = f.bottom - horizon;
        float cx = f.centerX();
        float phase = (t * 0.6f) % 2f;           // two rows per cycle keeps colours stable
        int cols = 9;
        float cellW = f.width() / 5f;             // width of a cell at the bottom edge
        Path pa = new Path();
        for (int row = 0; row < 26; row++) {
            float z0 = (row + 1 - phase), z1 = z0 + 1;
            if (z0 <= 0.2f) z0 = 0.2f;
            float y0 = horizon + depth / z0, y1 = horizon + depth / z1;
            if (y1 >= f.bottom) continue;
            y0 = Math.min(y0, f.bottom);
            float s0 = (y0 - horizon) / depth, s1 = (y1 - horizon) / depth;
            for (int col = -cols; col < cols; col++) {
                if (((row + col) & 1) != 0) continue;
                float xa = col * cellW, xb = (col + 1) * cellW;
                pa.moveTo(cx + xa * s1, y1);
                pa.lineTo(cx + xb * s1, y1);
                pa.lineTo(cx + xb * s0, y0);
                pa.lineTo(cx + xa * s0, y0);
                pa.close();
            }
        }
        c.drawPath(pa, tileA);
        // haze on the horizon
        win.setShader(new LinearGradient(0, horizon, 0, horizon + depth * 0.35f,
                0xFFFFC3E8, 0x00FFC3E8, Shader.TileMode.CLAMP));
        c.drawRect(f.left, horizon, f.right, horizon + depth * 0.35f, win);
        win.setShader(null);
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        String time = fullWidth(s.hhmm());
        String sec = s.showSeconds ? fullWidth(s.ss()) : null;
        String ap = s.use24h ? null : fullWidth(s.ampm());
        String d = s.dateInClock ? fullWidth(s.dateText.toUpperCase()) : null;

        // window frame sized from the text layout
        RectF area = s.split ? r : new RectF(r.left, r.top, r.right, r.top + r.height() * 0.6f);
        RectF inner = new RectF(area.left + area.width() * 0.12f, area.top + area.height() * 0.2f,
                area.right - area.width() * 0.12f, area.bottom - area.height() * 0.06f);
        layout.measure(inner, s, main, small, date, time, sec, ap, d, 0.62f);

        float bw = Math.max(2f, layout.timeCap * 0.04f);
        float pad = layout.timeCap * 0.35f;
        float titleH = layout.timeCap * 0.32f;
        float right = Math.max(layout.left + layout.timeW + (sec != null || ap != null
                ? layout.sideX - layout.left - layout.timeW + small.measureText(sec != null ? sec : ap) : 0),
                layout.centerX + (d != null ? date.measureText(d) / 2f : 0));
        float left = Math.min(layout.left, 2 * layout.centerX - right);
        right = 2 * layout.centerX - left;
        RectF body = new RectF(left - pad, layout.top - pad, right + pad, layout.bottom + pad);
        RectF frame = new RectF(body.left - bw * 2, body.top - titleH - bw * 2, body.right + bw * 2,
                body.bottom + bw * 2);

        // offset drop shadow
        win.setColor(0x55200040);
        c.drawRect(frame.left + bw * 4, frame.top + bw * 4, frame.right + bw * 4, frame.bottom + bw * 4, win);
        // classic grey chrome with bevel
        win.setColor(0xFFC0C0C0);
        c.drawRect(frame, win);
        win.setColor(0xFFFFFFFF);
        c.drawRect(frame.left, frame.top, frame.right, frame.top + bw, win);
        c.drawRect(frame.left, frame.top, frame.left + bw, frame.bottom, win);
        win.setColor(0xFF404040);
        c.drawRect(frame.left, frame.bottom - bw, frame.right, frame.bottom, win);
        c.drawRect(frame.right - bw, frame.top, frame.right, frame.bottom, win);

        // title bar
        RectF title = new RectF(frame.left + bw * 2, frame.top + bw * 2, frame.right - bw * 2,
                frame.top + bw * 2 + titleH - bw);
        win.setShader(new LinearGradient(title.left, 0, title.right, 0, 0xFF000080, 0xFF1084D0,
                Shader.TileMode.CLAMP));
        c.drawRect(title, win);
        win.setShader(null);
        titleText.setColor(0xFFFFFFFF);
        titleText.setTextAlign(Paint.Align.LEFT);
        titleText.setTextSize(titleH * 0.55f);
        c.drawText(fullWidth("time.exe"), title.left + titleH * 0.3f,
                centerBaseline(titleText, title.centerY()), titleText);
        // three little buttons
        float bs = title.height() * 0.72f;
        for (int i = 0; i < 3; i++) {
            float bx = title.right - (i + 1) * (bs + bw) - bw;
            float by = title.centerY() - bs / 2f;
            win.setColor(0xFFC0C0C0);
            c.drawRect(bx, by, bx + bs, by + bs, win);
            win.setColor(0xFF404040);
            c.drawRect(bx, by + bs - bw * 0.6f, bx + bs, by + bs, win);
            c.drawRect(bx + bs - bw * 0.6f, by, bx + bs, by + bs, win);
            titleText.setColor(0xFF000000);
            titleText.setTextAlign(Paint.Align.CENTER);
            titleText.setTextSize(bs * 0.7f);
            c.drawText(i == 0 ? "×" : (i == 1 ? "□" : "_"), bx + bs / 2f,
                    centerBaseline(titleText, by + bs / 2f), titleText);
        }

        // dark "screen" panel
        win.setShader(new LinearGradient(0, body.top, 0, body.bottom, 0xFF1B0F3B, 0xFF341A63,
                Shader.TileMode.CLAMP));
        c.drawRect(body, win);
        win.setShader(null);

        // chromatic offset text: cyan behind, pink in front
        float off = layout.timeCap * 0.04f;
        main.setColor(CYAN);
        small.setColor(CYAN);
        date.setColor(CYAN);
        c.save();
        c.translate(-off, off);
        layout.draw(c, main, small, date);
        c.restore();
        main.setColor(PINK);
        small.setColor(0xFFFFFFFF);
        date.setColor(0xFFFFE3F6);
        layout.draw(c, main, small, date);

        // japanese caption under the window
        deco.setColor(0xFFFFFFFF);
        deco.setTextAlign(Paint.Align.CENTER);
        deco.setTextSize(titleH * 0.6f);
        deco.setShadowLayer(titleH * 0.15f, 0, 0, PURPLE);
        deco.setLetterSpacing(0.5f);
        if (frame.bottom + titleH * 1.2f < area.bottom + area.height() * 0.06f) {
            c.drawText("ヴェイパーウェイヴ 時間",
                    frame.centerX(), frame.bottom + titleH * 1.1f, deco);
        }
    }
}
