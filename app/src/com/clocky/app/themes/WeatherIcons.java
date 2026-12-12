package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/** Simple single-colour weather glyphs, so they can be tinted to match any theme. */
public final class WeatherIcons {
    private WeatherIcons() {}

    private static final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    /** Draws the icon for a WMO code centred on (cx, cy) inside a box of size s. */
    public static void draw(Canvas c, int code, boolean day, float cx, float cy, float s, int color) {
        p.setColor(color);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.clearShadowLayer();
        float sw = s * 0.07f;
        if (code == 0 || code == 1) {
            if (day) sun(c, cx, cy, s * 0.5f, sw, code == 1);
            else moon(c, cx, cy, s * 0.4f);
        } else if (code == 2) {
            if (day) sun(c, cx + s * 0.18f, cy - s * 0.18f, s * 0.32f, sw * 0.8f, false);
            else moon(c, cx + s * 0.18f, cy - s * 0.2f, s * 0.26f);
            cloud(c, cx - s * 0.06f, cy + s * 0.1f, s * 0.8f, sw, true);
        } else if (code == 3) {
            cloud(c, cx, cy, s, sw, false);
        } else if (code == 45 || code == 48) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(sw);
            for (int i = 0; i < 4; i++) {
                float y = cy - s * 0.3f + i * s * 0.2f;
                float inset = (i % 2) * s * 0.12f;
                c.drawLine(cx - s * 0.42f + inset, y, cx + s * 0.42f - inset * 0.5f, y, p);
            }
        } else if (code >= 95) {
            cloud(c, cx, cy - s * 0.14f, s * 0.9f, sw, false);
            Path bolt = new Path();
            bolt.moveTo(cx + s * 0.04f, cy + s * 0.02f);
            bolt.lineTo(cx - s * 0.14f, cy + s * 0.26f);
            bolt.lineTo(cx + s * 0.0f, cy + s * 0.26f);
            bolt.lineTo(cx - s * 0.08f, cy + s * 0.48f);
            bolt.lineTo(cx + s * 0.16f, cy + s * 0.18f);
            bolt.lineTo(cx + s * 0.02f, cy + s * 0.18f);
            bolt.close();
            p.setStyle(Paint.Style.FILL);
            c.drawPath(bolt, p);
        } else if ((code >= 71 && code <= 77) || code == 85 || code == 86) {
            cloud(c, cx, cy - s * 0.14f, s * 0.9f, sw, false);
            p.setStyle(Paint.Style.FILL);
            for (int i = 0; i < 3; i++) {
                float x = cx - s * 0.22f + i * s * 0.22f;
                float y = cy + s * 0.26f + (i % 2) * s * 0.12f;
                c.drawCircle(x, y, s * 0.05f, p);
            }
        } else if (code >= 51) {
            cloud(c, cx, cy - s * 0.14f, s * 0.9f, sw, false);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(sw);
            int drops = code >= 63 && code <= 82 && code != 80 ? 4 : 3;
            for (int i = 0; i < drops; i++) {
                float x = cx - s * 0.24f + i * s * 0.48f / (drops - 1);
                c.drawLine(x, cy + s * 0.18f, x - s * 0.08f, cy + s * 0.42f, p);
            }
        } else {
            cloud(c, cx, cy, s, sw, false);
        }
        p.setStyle(Paint.Style.FILL);
    }

    private static void sun(Canvas c, float cx, float cy, float r, float sw, boolean wisp) {
        p.setStyle(Paint.Style.FILL);
        c.drawCircle(cx, cy, r * 0.42f, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(sw);
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * i / 4;
            float dx = (float) Math.cos(a), dy = (float) Math.sin(a);
            c.drawLine(cx + dx * r * 0.62f, cy + dy * r * 0.62f, cx + dx * r * 0.86f, cy + dy * r * 0.86f, p);
        }
        if (wisp) {
            c.drawLine(cx - r * 0.2f, cy + r * 0.95f, cx + r * 0.9f, cy + r * 0.95f, p);
        }
    }

    private static void moon(Canvas c, float cx, float cy, float r) {
        Path m = new Path();
        m.addCircle(cx, cy, r, Path.Direction.CW);
        Path cut = new Path();
        cut.addCircle(cx + r * 0.5f, cy - r * 0.35f, r * 0.85f, Path.Direction.CW);
        m.op(cut, Path.Op.DIFFERENCE);
        p.setStyle(Paint.Style.FILL);
        c.drawPath(m, p);
    }

    /** Outlined cloud (or filled when {@code solid}, so it hides a sun behind it). */
    private static void cloud(Canvas c, float cx, float cy, float s, float sw, boolean solid) {
        Path cl = new Path();
        float w = s * 0.8f, h = s * 0.34f;
        float left = cx - w / 2f, bottom = cy + h * 0.6f;
        cl.addRoundRect(new RectF(left, bottom - h, left + w, bottom), h / 2f, h / 2f, Path.Direction.CW);
        Path puff = new Path();
        puff.addCircle(cx - w * 0.14f, bottom - h * 0.95f, h * 0.62f, Path.Direction.CW);
        cl.op(puff, Path.Op.UNION);
        puff.reset();
        puff.addCircle(cx + w * 0.16f, bottom - h * 1.05f, h * 0.82f, Path.Direction.CW);
        cl.op(puff, Path.Op.UNION);
        if (solid) {
            int col = p.getColor();
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFF000000);
            p.setAlpha(150);
            c.drawPath(cl, p);
            p.setColor(col);
        }
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(sw);
        c.drawPath(cl, p);
    }
}
