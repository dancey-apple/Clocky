package com.clocky.app.themes;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;

import com.clocky.app.ClockState;

/** Digital rain of green glyphs with the time cut out in the middle. */
public class MatrixTheme extends ClockTheme {

    private static final String GLYPHS =
            "ｦｧｨｩｪｫｬｭｮｯｱｲｳｴ"
                    + "ｵｶｷｸｹｺｻｼｽｾｿﾀﾁﾂ"
                    + "ﾃﾄﾅﾆﾇﾈﾉﾊﾋﾌﾍﾎﾏﾐ"
                    + "ﾑﾒﾓﾔﾕﾖﾗﾘﾙﾚﾛﾜﾝ"
                    + "0123456789Z:.=*+-<>";
    private static final int GREEN = 0xFF3CFF6E;

    private final Paint rain = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint box = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TimeLayout layout = new TimeLayout();
    private final char[] one = new char[1];

    public MatrixTheme() {
        rain.setTypeface(font("monospace", Typeface.NORMAL));
        rain.setTextAlign(Paint.Align.CENTER);
        Typeface mono = font("monospace", Typeface.BOLD);
        main.setTypeface(mono);
        small.setTypeface(mono);
        date.setTypeface(font("monospace", Typeface.NORMAL));
        date.setLetterSpacing(0.1f);
    }

    @Override public String id() { return "matrix"; }
    @Override public String name() { return "Matrix"; }
    @Override public boolean animated(ClockState s) { return true; }

    @Override
    protected int auxColor(ClockState s) {
        return GREEN;
    }

    @Override
    protected Typeface auxTypeface() {
        return font("monospace", Typeface.NORMAL);
    }

    @Override
    public void drawBackground(Canvas c, RectF f, ClockState s) {
        c.drawColor(0xFF000000);
        float gs = Math.max(14f, Math.min(f.width(), f.height()) * 0.032f);
        rain.setTextSize(gs);
        int cols = (int) (f.width() / gs) + 1;
        int rows = (int) (f.height() / gs) + 1;
        float t = s.anim / 1000f;
        int n = GLYPHS.length();
        for (int col = 0; col < cols; col++) {
            float speed = 6f + rand(col * 3) * 14f;                  // rows per second
            int len = 8 + (int) (rand(col * 3 + 1) * 18);
            float total = rows + len + rand(col * 3 + 2) * rows;
            float head = (rand(col * 3 + 2) * total + t * speed) % total;
            int headRow = (int) head;
            float x = f.left + col * gs + gs / 2f;
            for (int k = 0; k < len; k++) {
                int row = headRow - k;
                if (row < 0 || row >= rows) continue;
                // glyphs mutate now and then
                int mut = (int) (t * (1.5f + rand(col * 7 + row) * 3f));
                one[0] = GLYPHS.charAt((int) (rand(col * 131 + row * 17 + mut) * n) % n);
                int alpha = (int) (255 * (1f - k / (float) len));
                rain.setColor(k == 0 ? 0xFFE8FFE8 : withAlpha(k < 3 ? 0xFF9CFFB0 : 0xFF19C24A, alpha));
                c.drawText(one, 0, 1, x, f.top + (row + 1) * gs, rain);
            }
        }
    }

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        RectF inner = new RectF(r.left + r.width() * 0.06f, r.top, r.right - r.width() * 0.06f, r.bottom);
        layoutStandard(layout, inner, s, main, small, date, 0.5f);
        float pad = layout.timeCap * 0.35f;
        float right = layout.sideX + (layout.sec != null || layout.ampm != null
                ? small.measureText(layout.sec != null ? layout.sec : layout.ampm) : 0f);
        if (layout.sec == null && layout.ampm == null) right = layout.left + layout.timeW;
        float dateHalf = layout.date != null ? date.measureText(layout.date) / 2f : 0f;
        float l = Math.min(layout.left, layout.centerX - dateHalf) - pad;
        float rr = Math.max(right, layout.centerX + dateHalf) + pad;
        RectF b = new RectF(l, layout.top - pad, rr, layout.bottom + pad);
        box.setStyle(Paint.Style.FILL);
        box.setColor(0xE6000000);
        c.drawRect(b, box);
        box.setStyle(Paint.Style.STROKE);
        box.setStrokeWidth(Math.max(2f, layout.timeCap * 0.02f));
        box.setColor(0xAA19C24A);
        box.setShadowLayer(layout.timeCap * 0.08f, 0, 0, GREEN);
        c.drawRect(b, box);
        box.clearShadowLayer();

        main.setColor(0xFFCFFFD9);
        main.setShadowLayer(layout.timeCap * 0.1f, 0, 0, GREEN);
        small.setColor(GREEN);
        small.setShadowLayer(layout.timeCap * 0.06f, 0, 0, GREEN);
        date.setColor(GREEN);
        layout.draw(c, main, small, date);

        // blinking terminal cursor after the date / time
        if (s.millis < 500) {
            float cw = layout.date != null ? date.getTextSize() * 0.6f : small.getTextSize() * 0.6f;
            float cyB = layout.date != null ? layout.dateBaseline : layout.baseline;
            float cxL = layout.date != null ? layout.centerX + dateHalf + cw * 0.4f : right + cw * 0.4f;
            box.setStyle(Paint.Style.FILL);
            box.setColor(GREEN);
            float ch = layout.date != null ? date.getTextSize() * 0.75f : small.getTextSize() * 0.75f;
            c.drawRect(cxL, cyB - ch, cxL + cw, cyB, box);
        }
    }
}
