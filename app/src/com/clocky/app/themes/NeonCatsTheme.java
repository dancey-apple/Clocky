package com.clocky.app.themes;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import com.clocky.app.ClockState;

/**
 * Comic-book neon magic: a halftone-dotted purple wall with glowing line-art cats and
 * spell sigils floating around, and chunky ink-outlined digits with a misprinted shadow.
 */
public class NeonCatsTheme extends ClockTheme {

    private static final int PINK = 0xFFFF3FB4;
    private static final int CYAN = 0xFF3FF5E6;
    private static final int LIME = 0xFF8CFF5A;
    private static final int ORANGE = 0xFFFF8A4C;
    private static final int VIOLET = 0xFFA45CFF;
    private static final int INK = 0xFF120818;

    private final Paint bg = new Paint();
    private final Paint dots = new Paint();
    private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint main = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint date = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TimeLayout layout = new TimeLayout();
    private final Matrix mx = new Matrix();
    private final Path tmp = new Path();
    /** Tints the white halftone dots a translucent deep violet. */
    private final PorterDuffColorFilter halftoneTint =
            new PorterDuffColorFilter(0x6A2A0A55, PorterDuff.Mode.SRC_IN);

    private Bitmap dotTile;
    private float dotTileSize;

    public NeonCatsTheme() {
        Typeface black = font("sans-serif-black", Typeface.NORMAL);
        main.setTypeface(black);
        main.setFontFeatureSettings("tnum");
        ink.setTypeface(black);
        ink.setFontFeatureSettings("tnum");
        ink.setStyle(Paint.Style.STROKE);
        ink.setStrokeJoin(Paint.Join.ROUND);
        small.setTypeface(black);
        date.setTypeface(font("sans-serif-condensed", Typeface.BOLD));
        date.setLetterSpacing(0.22f);
        for (Paint p : new Paint[]{glow, line}) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
        }
    }

    @Override public String id() { return "neoncats"; }
    @Override public String name() { return "Neon Cats"; }
    @Override public boolean animated(ClockState s) { return true; }
    @Override protected int auxColor(ClockState s) { return CYAN; }
    @Override protected Typeface auxTypeface() { return font("sans-serif-condensed", Typeface.BOLD); }

    /** A repeating halftone dot, sized to the screen so it reads like print. */
    private BitmapShader dotShader(float m) {
        float size = Math.max(6f, m * 0.009f);
        if (dotTile == null || dotTileSize != size) {
            int n = Math.round(size);
            dotTile = Bitmap.createBitmap(n, n, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(dotTile);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(0xFFFFFFFF);
            c.drawCircle(n / 2f, n / 2f, n * 0.28f, p);
            dotTileSize = size;
        }
        return new BitmapShader(dotTile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
    }

    @Override
    public void drawBackground(Canvas c, RectF f, ClockState s) {
        float m = Math.min(f.width(), f.height());
        float t = s.anim / 1000f;
        bg.setShader(new RadialGradient(f.centerX(), f.centerY() * 0.9f, Math.max(f.width(), f.height()) * 0.75f,
                new int[]{0xFF3A1A5C, 0xFF22103A, 0xFF0B0614}, new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(f, bg);

        // coloured light pools behind the drawings, like the glow on a wall
        bg.setShader(new RadialGradient(f.left + f.width() * 0.15f, f.top + f.height() * 0.25f, m * 0.5f,
                0x3329E0D0, 0x0029E0D0, Shader.TileMode.CLAMP));
        c.drawRect(f, bg);
        bg.setShader(new RadialGradient(f.right - f.width() * 0.15f, f.bottom - f.height() * 0.2f, m * 0.55f,
                0x33FF3FB4, 0x00FF3FB4, Shader.TileMode.CLAMP));
        c.drawRect(f, bg);

        // halftone print dots over everything
        dots.setShader(dotShader(m));
        dots.setAlpha(26);
        c.drawRect(f, dots);

        // ink vignette
        bg.setShader(new RadialGradient(f.centerX(), f.centerY(), Math.max(f.width(), f.height()) * 0.72f,
                0x00000000, 0xCC05020A, Shader.TileMode.CLAMP));
        c.drawRect(f, bg);

        // floor line at the bottom with a cyan rim
        float fy = f.bottom - f.height() * 0.06f;
        fillP.setShader(new LinearGradient(0, fy, 0, f.bottom, 0xFF2A1540, 0xFF0B0614, Shader.TileMode.CLAMP));
        c.drawRect(f.left, fy, f.right, f.bottom, fillP);
        fillP.setShader(null);
        neonStroke(c, linePath(f.left, fy, f.right, fy), withAlpha(VIOLET, 160), m * 0.003f, m * 0.012f);

        // the drawings, each gently floating
        // a touch bigger on tall narrow screens, smaller when folded (the time fills the top)
        float sz = s.split ? m * 0.14f : Math.max(m * 0.21f, Math.min(f.height() * 0.12f, f.width() * 0.3f));
        float bob = (float) Math.sin(t * 1.1) * m * 0.006f;
        float tail = (float) Math.sin(t * 1.4);
        boolean blink = (t % 5.3f) < 0.14f;

        // top-left: cyan sitting cat facing right
        if (!s.split) drawSittingCat(c, f.left + m * 0.05f, f.top + m * 0.06f + bob, sz, false, CYAN, tail, blink, t);
        // bottom-left: pink cat strolling, tail curled up
        float wSz = sz * 0.85f;
        drawWalkingCat(c, f.left + m * 0.04f, fy - wSz * 1.0f - bob * 0.5f, wSz, false, PINK, tail, blink, t + 1.3f);
        // bottom-right: lime sitting cat facing left
        drawSittingCat(c, f.right - m * 0.05f - sz, fy - sz * 1.02f + bob * 0.6f, sz, true, LIME, -tail, (t % 6.1f) < 0.14f, t + 2.1f);
        // spell sigils along the top, clear of the weather badge in the corner
        if (!s.split) {
            boolean tall = f.height() > f.width() * 1.4f;
            drawFlameSigil(c, f.left + f.width() * (tall ? 0.56f : 0.36f), f.top + m * 0.13f - bob, m * 0.075f, ORANGE, PINK, t);
            drawEyeSigil(c, f.left + f.width() * (tall ? 0.82f : 0.62f), f.top + m * 0.12f + bob, m * 0.065f, CYAN, t);
        }
        // little swirl sigil on the floor between the cats
        drawSwirl(c, f.centerX(), fy - m * 0.09f + bob, m * 0.045f, VIOLET, t);

        // drifting sparks
        for (int i = 0; i < 36; i++) {
            float life = (rand(i * 3) + t * (0.05f + 0.06f * rand(i * 3 + 1))) % 1f;
            float x = f.left + rand(i * 3 + 2) * f.width() + (float) Math.sin(t + i) * m * 0.01f;
            float y = f.bottom - life * f.height();
            int col = new int[]{PINK, CYAN, LIME, ORANGE}[i % 4];
            fillP.setColor(withAlpha(col, (int) (220 * Math.sin(life * Math.PI))));
            fillP.setShadowLayer(m * 0.008f, 0, 0, col);
            c.drawCircle(x, y, Math.max(1.5f, m * 0.0032f), fillP);
        }
        fillP.clearShadowLayer();
    }

    // ------------------------------------------------------------------ neon drawing helpers

    private static Path linePath(float x0, float y0, float x1, float y1) {
        Path p = new Path();
        p.moveTo(x0, y0);
        p.lineTo(x1, y1);
        return p;
    }

    /** Glowing tube: wide soft bloom, coloured core with glow, and a pale hot centre. */
    private void neonStroke(Canvas c, Path p, int col, float w, float bloom) {
        glow.setColor(withAlpha(col, 60));
        glow.setStrokeWidth(w * 4f);
        glow.setShadowLayer(bloom, 0, 0, withAlpha(col, 200));
        c.drawPath(p, glow);
        glow.clearShadowLayer();
        line.setColor(col);
        line.setStrokeWidth(w);
        line.setShadowLayer(bloom * 0.5f, 0, 0, col);
        c.drawPath(p, line);
        line.clearShadowLayer();
        line.setColor(blend(col, 0xFFFFFFFF, 0.6f));
        line.setStrokeWidth(w * 0.35f);
        c.drawPath(p, line);
    }

    /** Maps a path drawn in a unit box to the screen at (x, y) with height h, optionally mirrored. */
    private Path place(Path unit, float x, float y, float h, float boxW, boolean mirror) {
        mx.reset();
        if (mirror) {
            mx.setScale(-h, h);
            mx.postTranslate(x + boxW * h, y);
        } else {
            mx.setScale(h, h);
            mx.postTranslate(x, y);
        }
        tmp.reset();
        unit.transform(mx, tmp);
        return tmp;
    }

    /** Sitting cat in profile, facing right, in a 1 x 1 box. */
    private void drawSittingCat(Canvas c, float x, float y, float h, boolean mirror, int col, float tail,
                                boolean blink, float t) {
        Path p = new Path();
        // ears and head
        p.moveTo(0.52f, 0.17f);
        p.lineTo(0.535f, 0.02f);
        p.lineTo(0.61f, 0.11f);
        p.quadTo(0.635f, 0.095f, 0.66f, 0.11f);
        p.lineTo(0.745f, 0.02f);
        p.lineTo(0.755f, 0.18f);
        p.cubicTo(0.80f, 0.30f, 0.72f, 0.38f, 0.64f, 0.38f);
        p.cubicTo(0.56f, 0.38f, 0.47f, 0.30f, 0.52f, 0.17f);
        // chest and front leg
        p.moveTo(0.71f, 0.36f);
        p.cubicTo(0.75f, 0.50f, 0.73f, 0.72f, 0.71f, 0.95f);
        p.quadTo(0.70f, 0.98f, 0.66f, 0.98f);
        p.lineTo(0.61f, 0.98f);
        p.moveTo(0.64f, 0.98f);
        p.cubicTo(0.64f, 0.85f, 0.64f, 0.78f, 0.645f, 0.70f);
        // back, haunch and base
        p.moveTo(0.54f, 0.33f);
        p.cubicTo(0.40f, 0.40f, 0.27f, 0.55f, 0.27f, 0.78f);
        p.cubicTo(0.27f, 0.93f, 0.36f, 0.98f, 0.48f, 0.98f);
        p.lineTo(0.61f, 0.98f);
        p.moveTo(0.50f, 0.98f);
        p.cubicTo(0.52f, 0.84f, 0.46f, 0.72f, 0.38f, 0.66f);
        // tail sweeping round the front, swaying
        float sw = tail * 0.05f;
        p.moveTo(0.29f, 0.90f);
        p.cubicTo(0.10f, 0.97f, 0.03f + sw, 0.78f, 0.10f + sw, 0.62f);
        p.cubicTo(0.15f + sw, 0.50f, 0.08f + sw * 1.5f, 0.42f, 0.04f + sw * 1.5f, 0.47f);
        // whiskers and nose
        p.moveTo(0.70f, 0.30f);
        p.lineTo(0.86f, 0.27f);
        p.moveTo(0.70f, 0.315f);
        p.lineTo(0.87f, 0.33f);
        p.moveTo(0.58f, 0.30f);
        p.lineTo(0.44f, 0.28f);
        // a couple of doodle spots on the haunch, like the references
        p.addCircle(0.40f, 0.78f, 0.035f, Path.Direction.CW);
        p.moveTo(0.44f, 0.60f);
        p.quadTo(0.47f, 0.56f, 0.50f, 0.60f);

        float w = Math.max(1.5f, h * 0.013f);
        neonStroke(c, place(p, x, y, h, 1f, mirror), col, w, h * 0.06f);
        drawEyes(c, new float[]{0.595f, 0.24f, 0.69f, 0.24f}, x, y, h, 1f, mirror, col, blink);
    }

    /** Cat walking, facing left, tail curled up behind; box is 1.45 wide by 1 high. */
    private void drawWalkingCat(Canvas c, float x, float y, float h, boolean mirror, int col, float tail,
                                boolean blink, float t) {
        Path p = new Path();
        float step = (float) Math.sin(t * 2.2) * 0.03f;
        // head with ears
        p.moveTo(0.12f, 0.26f);
        p.lineTo(0.10f, 0.10f);
        p.lineTo(0.20f, 0.20f);
        p.quadTo(0.22f, 0.185f, 0.24f, 0.19f);
        p.lineTo(0.32f, 0.08f);
        p.lineTo(0.335f, 0.25f);
        p.cubicTo(0.38f, 0.42f, 0.32f, 0.52f, 0.22f, 0.52f);
        p.cubicTo(0.12f, 0.52f, 0.04f, 0.40f, 0.12f, 0.26f);
        // back and rump
        p.moveTo(0.34f, 0.32f);
        p.cubicTo(0.55f, 0.29f, 0.85f, 0.30f, 1.05f, 0.36f);
        p.cubicTo(1.15f, 0.40f, 1.16f, 0.55f, 1.10f, 0.61f);
        // belly
        p.moveTo(0.31f, 0.52f);
        p.cubicTo(0.45f, 0.63f, 0.85f, 0.65f, 1.00f, 0.61f);
        // legs, stepping
        p.moveTo(0.37f, 0.56f);
        p.lineTo(0.34f - step, 0.95f);
        p.lineTo(0.28f - step, 0.97f);
        p.moveTo(0.45f, 0.60f);
        p.lineTo(0.48f + step, 0.95f);
        p.lineTo(0.53f + step, 0.97f);
        p.moveTo(0.95f, 0.63f);
        p.lineTo(0.91f + step, 0.95f);
        p.lineTo(0.86f + step, 0.97f);
        p.moveTo(1.08f, 0.58f);
        p.quadTo(1.13f, 0.78f, 1.10f - step, 0.95f);
        p.lineTo(1.05f - step, 0.97f);
        // tail up with a curl at the tip
        float sw = tail * 0.04f;
        p.moveTo(1.10f, 0.40f);
        p.cubicTo(1.24f, 0.34f, 1.20f + sw, 0.08f, 1.30f + sw, -0.04f);
        p.cubicTo(1.37f + sw, -0.13f, 1.45f + sw, -0.03f, 1.38f + sw, 0.03f);
        // whiskers
        p.moveTo(0.14f, 0.43f);
        p.lineTo(-0.02f, 0.40f);
        p.moveTo(0.14f, 0.45f);
        p.lineTo(-0.01f, 0.48f);
        // doodle markings on the body
        p.addCircle(0.75f, 0.45f, 0.03f, Path.Direction.CW);
        p.moveTo(0.58f, 0.42f);
        p.quadTo(0.62f, 0.37f, 0.66f, 0.42f);
        p.moveTo(0.90f, 0.40f);
        p.lineTo(0.94f, 0.47f);

        float w = Math.max(1.5f, h * 0.013f);
        neonStroke(c, place(p, x, y, h, 1.45f, mirror), col, w, h * 0.06f);
        drawEyes(c, new float[]{0.17f, 0.34f, 0.27f, 0.34f}, x, y, h, 1.45f, mirror, col, blink);
    }

    private void drawEyes(Canvas c, float[] pts, float x, float y, float h, float boxW, boolean mirror,
                          int col, boolean blink) {
        for (int i = 0; i < pts.length; i += 2) {
            float ex = mirror ? x + (boxW - pts[i]) * h : x + pts[i] * h;
            float ey = y + pts[i + 1] * h;
            float rw = h * 0.028f, rh = blink ? h * 0.004f : h * 0.02f;
            fillP.setColor(blend(col, 0xFFFFFFFF, 0.5f));
            fillP.setShadowLayer(h * 0.04f, 0, 0, col);
            c.drawOval(new RectF(ex - rw, ey - rh, ex + rw, ey + rh), fillP);
        }
        fillP.clearShadowLayer();
    }

    /** Spiral wrapped in licking flames. */
    private void drawFlameSigil(Canvas c, float cx, float cy, float r, int flameCol, int coreCol, float t) {
        Path flames = new Path();
        for (int i = 0; i < 5; i++) {
            float k = (i - 2) / 2f;
            float fl = 1f + 0.15f * (float) Math.sin(t * 6 + i * 1.7);
            float bx = cx + k * r * 0.55f;
            float top = cy - r * (1.3f - Math.abs(k) * 0.45f) * fl;
            flames.moveTo(bx - r * 0.22f, cy + r * 0.1f);
            flames.cubicTo(bx - r * 0.25f, cy - r * 0.4f, bx + r * 0.05f, top + r * 0.3f, bx + r * 0.1f * (float) Math.sin(t * 3 + i), top);
            flames.cubicTo(bx + r * 0.2f, top + r * 0.4f, bx + r * 0.25f, cy - r * 0.3f, bx + r * 0.22f, cy + r * 0.1f);
        }
        float w = Math.max(1.5f, r * 0.06f);
        neonStroke(c, flames, flameCol, w, r * 0.3f);
        neonStroke(c, spiral(cx, cy + r * 0.15f, r * 0.55f, t * 0.8f), coreCol, w, r * 0.3f);
    }

    /** Eye in a teardrop bubble, with a drip. */
    private void drawEyeSigil(Canvas c, float cx, float cy, float r, int col, float t) {
        Path p = new Path();
        p.addCircle(cx, cy, r, Path.Direction.CW);
        p.moveTo(cx - r * 0.25f, cy + r * 0.97f);
        p.quadTo(cx, cy + r * 1.7f, cx + r * 0.05f, cy + r * 1.9f);
        p.addCircle(cx + r * 0.05f, cy + r * 2.05f, r * 0.1f, Path.Direction.CW);
        // eye looking around slowly
        float lx = (float) Math.sin(t * 0.7) * r * 0.2f;
        p.moveTo(cx - r * 0.55f, cy);
        p.quadTo(cx, cy - r * 0.45f, cx + r * 0.55f, cy);
        p.quadTo(cx, cy + r * 0.45f, cx - r * 0.55f, cy);
        p.addCircle(cx + lx, cy, r * 0.17f, Path.Direction.CW);
        float w = Math.max(1.5f, r * 0.07f);
        neonStroke(c, p, col, w, r * 0.35f);
    }

    private void drawSwirl(Canvas c, float cx, float cy, float r, int col, float t) {
        float w = Math.max(1.5f, r * 0.08f);
        neonStroke(c, spiral(cx, cy, r, -t * 0.6f), col, w, r * 0.35f);
        Path sp = new Path();
        for (int i = 0; i < 3; i++) {
            double a = t * 0.9 + i * 2.1;
            float px = cx + (float) Math.cos(a) * r * 1.4f, py = cy + (float) Math.sin(a) * r * 1.4f;
            sp.addCircle(px, py, r * 0.08f, Path.Direction.CW);
        }
        neonStroke(c, sp, col, w * 0.7f, r * 0.3f);
    }

    private static Path spiral(float cx, float cy, float r, float rot) {
        Path p = new Path();
        int n = 48;
        for (int i = 0; i <= n; i++) {
            float k = i / (float) n;
            double a = rot + k * Math.PI * 4.2;
            float rr = r * (0.08f + 0.92f * k);
            float x = cx + (float) Math.cos(a) * rr, y = cy + (float) Math.sin(a) * rr;
            if (i == 0) p.moveTo(x, y);
            else p.lineTo(x, y);
        }
        return p;
    }

    // ------------------------------------------------------------------ the time

    @Override
    public void drawClock(Canvas c, RectF r, ClockState s) {
        float m = Math.min(r.width(), r.height());
        // keep to the middle band so the cats and sigils above and below stay visible
        RectF area = s.split
                ? new RectF(r.left + r.width() * 0.08f, r.top, r.right - r.width() * 0.08f, r.bottom)
                : new RectF(r.left + r.width() * 0.08f, r.top + m * 0.12f, r.right - r.width() * 0.08f,
                        r.bottom - m * 0.25f);
        layoutStandard(layout, area, s, main, small, date, s.split ? 0.55f : 0.8f);
        if (layout.date != null) layout.date = layout.date.toUpperCase();
        float cap = layout.timeCap;
        float off = cap * 0.06f;

        // misprinted cyan shadow, offset like a comic print run
        main.setShader(null);
        main.setColor(withAlpha(CYAN, 200));
        main.clearShadowLayer();
        c.save();
        c.translate(off * 1.2f, off);
        c.drawText(layout.time, layout.left, layout.baseline, main);
        c.restore();

        // thick ink outline
        ink.setTextSize(main.getTextSize());
        ink.setStrokeWidth(cap * 0.12f);
        ink.setColor(INK);
        c.drawText(layout.time, layout.left, layout.baseline, ink);

        // hot pink to violet fill with a neon bloom
        main.setShader(new LinearGradient(0, layout.baseline - cap, 0, layout.baseline,
                new int[]{0xFFFF7AD1, PINK, VIOLET}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        main.setShadowLayer(cap * 0.14f, 0, 0, withAlpha(PINK, 150));
        main.setTextAlign(Paint.Align.LEFT);
        c.drawText(layout.time, layout.left, layout.baseline, main);
        main.clearShadowLayer();

        // halftone shading on the lower half of the digits
        c.save();
        c.clipRect(layout.left - cap, layout.baseline - cap * 0.5f, layout.left + layout.timeW + cap, layout.baseline + cap);
        main.setShader(dotShader(m));
        main.setColorFilter(halftoneTint);
        c.drawText(layout.time, layout.left, layout.baseline, main);
        c.restore();
        main.setShader(null);
        main.setColorFilter(null);

        // white comic highlight streaks on the upper left of the digits
        ink.setStrokeWidth(cap * 0.025f);
        ink.setColor(0xCCFFFFFF);
        c.save();
        c.clipRect(layout.left - cap, layout.baseline - cap * 1.05f, layout.left + layout.timeW + cap, layout.baseline - cap * 0.78f);
        c.translate(-cap * 0.02f, -cap * 0.02f);
        c.drawText(layout.time, layout.left, layout.baseline, ink);
        c.restore();

        // seconds / AM-PM in neon cyan, date in lime
        small.setColor(blend(CYAN, 0xFFFFFFFF, 0.3f));
        small.setShadowLayer(cap * 0.08f, 0, 0, CYAN);
        date.setColor(blend(LIME, 0xFFFFFFFF, 0.25f));
        date.setShadowLayer(cap * 0.07f, 0, 0, LIME);
        String time = layout.time;
        layout.time = "";
        layout.draw(c, main, small, date);
        layout.time = time;
    }
}
