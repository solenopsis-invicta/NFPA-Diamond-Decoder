package io.github.solenopsis.nfpadiamond;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

/** Interactive NFPA 704 diamond. Quadrants: left=blue health, top=red flammability,
 *  right=yellow instability, bottom=white special. Tap a quadrant to pick its value. */
public class DiamondView extends View {

    public static class Sel {
        public int health = -1, flam = -1, inst = -1;  // -1 = blank
        public String special = null;                   // glyph or null
        public transient int quadrant = -1;             // quadrant to highlight
        public boolean anySelected() {
            return health >= 0 || flam >= 0 || inst >= 0 || special != null;
        }
        public void clearAll() { health = flam = inst = -1; special = null; }
        public void clear(int quadrant) {
            switch (quadrant) {
                case NfpaData.Q_HEALTH: health = -1; break;
                case NfpaData.Q_FLAM: flam = -1; break;
                case NfpaData.Q_INST: inst = -1; break;
                case NfpaData.Q_SPECIAL: special = null; break;
            }
        }
        public String summary() {
            StringBuilder sb = new StringBuilder();
            sb.append("HEALTH ").append(health < 0 ? "—" : String.valueOf(health));
            sb.append("  ·  FLAM ").append(flam < 0 ? "—" : String.valueOf(flam));
            sb.append("  ·  INST ").append(inst < 0 ? "—" : String.valueOf(inst));
            sb.append("  ·  SPECIAL ").append(special == null ? "—" : special);
            return sb.toString();
        }
    }

    public interface OnQuadrantTapListener { void onQuadrantTap(int quadrant); }

    private final Sel sel = new Sel();
    private OnQuadrantTapListener listener;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint symbolText = new Paint(Paint.ANTI_ALIAS_FLAG);

    public DiamondView(Context c) { this(c, null); }
    public DiamondView(Context c, AttributeSet a) { this(c, a, 0); }
    public DiamondView(Context c, AttributeSet a, int s) {
        super(c, a, s);
        stroke.setColor(0xFF1B1B1B);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(4f);
        text.setColor(Color.WHITE);
        text.setTextAlign(Paint.Align.CENTER);
        text.setFakeBoldText(true);
        symbolText.setColor(0xFF1B1B1B);
        symbolText.setTextAlign(Paint.Align.CENTER);
        symbolText.setFakeBoldText(true);
        setClickable(true);
    }

    public Sel getSelection() { return sel; }
    public void setListener(OnQuadrantTapListener l) { listener = l; }
    public void refresh() { invalidate(); }

    @Override
    protected void onMeasure(int w, int h) {
        int wSpec = MeasureSpec.getSize(w);
        int hSpec = MeasureSpec.getSize(h);
        int size = Math.min(wSpec, Math.max(hSpec, wSpec)); // square-ish, prefer width
        if (wSpec <= 0) size = hSpec;
        setMeasuredDimension(resolve(size, w), resolve(size, h));
    }
    private int resolve(int size, int spec) {
        int mode = MeasureSpec.getMode(spec);
        if (mode == MeasureSpec.EXACTLY) return spec;
        if (mode == MeasureSpec.AT_MOST) return Math.min(size, spec);
        return size;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float r = Math.min(getWidth(), getHeight()) / 2f - stroke.getStrokeWidth() * 2f;
        float cx = getWidth() / 2f, cy = getHeight() / 2f;
        drawDiamond(canvas, cx, cy, r, sel, true);
    }

    /** Shared renderer: also used for the printed placard. */
    public static void drawDiamond(Canvas canvas, float cx, float cy, float r, Sel sel,
                                   boolean interactive) {
        float[][] pts = quadCentroids(cx, cy, r);
        // quadrant polygons: top(red), right(yellow), bottom(white), left(blue)
        drawQuadPoly(canvas, cx, cy, r, 0, 0xFFD32F2F); // top red
        drawQuadPoly(canvas, cx, cy, r, 1, 0xFFF9A825); // right yellow
        drawQuadPoly(canvas, cx, cy, r, 2, 0xFFFFFFFF); // bottom white
        drawQuadPoly(canvas, cx, cy, r, 3, 0xFF1565C0); // left blue

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(0xFF1B1B1B);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(3f, r * 0.03f));
        // black border around each quadrant "square"
        for (int q = 0; q < 4; q++) canvas.drawPath(quadPath(cx, cy, r, q), p);
        // outer diamond border
        canvas.drawPath(diamondPath(cx, cy, r), p);

        if (interactive && sel != null) {
            Paint hl = new Paint(Paint.ANTI_ALIAS_FLAG);
            hl.setStyle(Paint.Style.STROKE);
            hl.setStrokeWidth(Math.max(6f, r * 0.06f));
            hl.setColor(0xFF000000);
            // quadrant IDs (health=0/left, flam=1/top, inst=2/right, special=3/bottom)
            // map to drawing indices (top=0, right=1, bottom=2, left=3)
            int q = sel.quadrant;
            if (q >= 0) canvas.drawPath(quadPath(cx, cy, r, (q + 3) % 4), hl);
        }

        // numbers
        Paint t = new Paint(Paint.ANTI_ALIAS_FLAG);
        t.setTextAlign(Paint.Align.CENTER);
        t.setFakeBoldText(true);
        float ts = r * 0.42f;
        t.setTextSize(ts);
        if (sel != null) {
            // left (health/blue)
            t.setColor(Color.WHITE);
            if (sel.health >= 0) canvas.drawText(String.valueOf(sel.health), pts[3][0], pts[3][1] + ts * 0.35f, t);
            // top (flam/red)
            if (sel.flam >= 0) canvas.drawText(String.valueOf(sel.flam), pts[0][0], pts[0][1] + ts * 0.35f, t);
            // right (inst/yellow) — dark text on yellow
            t.setColor(0xFF1B1B1B);
            if (sel.inst >= 0) canvas.drawText(String.valueOf(sel.inst), pts[1][0], pts[1][1] + ts * 0.35f, t);
            // bottom (white) — symbol glyph, smaller
            if (sel.special != null) {
                Paint st = new Paint(t);
                st.setTextSize(r * 0.26f);
                float baseline = pts[2][1] + st.getTextSize() * 0.35f;
                float s = st.getTextSize();
                float cyQ = pts[2][1];
                android.graphics.Bitmap gbm = glyphBitmap(sel.special);
                if (gbm != null) {
                    drawGlyphBitmap(canvas, gbm, pts[2][0], cyQ, r);
                } else if ("OX".equals(sel.special)) {
                    drawFlameOverCircle(canvas, pts[2][0], cyQ, s);
                } else if ("EXP".equals(sel.special)) {
                    drawExplodingBomb(canvas, pts[2][0], cyQ, s);
                } else if ("GAS".equals(sel.special)) {
                    drawGasCylinder(canvas, pts[2][0], cyQ, s);
                } else {
                    canvas.drawText(sel.special, pts[2][0], baseline, st);
                }
                // hand-drawn strikethrough for the water-reactive "W" (combining chars render unreliably)
                if ("W".equals(sel.special)) {
                    float tw = st.measureText("W");
                    Paint sp = new Paint(Paint.ANTI_ALIAS_FLAG);
                    sp.setColor(0xFF1B1B1B);
                    sp.setStrokeWidth(Math.max(2f, st.getTextSize() * 0.09f));
                    canvas.drawLine(pts[2][0] - tw / 2f, pts[2][1],
                                    pts[2][0] + tw / 2f, pts[2][1], sp);
                }
            }
        }
    }

    // ---- GHS pictogram glyphs extracted from the reference poster ----
    private static android.content.Context sCtx;
    private static final java.util.HashMap<String, android.graphics.Bitmap> sGlyphs = new java.util.HashMap<>();
    private static final java.util.HashMap<String, String> GLYPH_ASSET = new java.util.HashMap<>();
    static {
        GLYPH_ASSET.put("OX", "ghs_ox");
        GLYPH_ASSET.put("EXP", "ghs_exp");
        GLYPH_ASSET.put("GAS", "ghs_gas");
        GLYPH_ASSET.put("COR", "ghs_cor");
        GLYPH_ASSET.put("IRR", "ghs_irr");
        GLYPH_ASSET.put("♻", "ghs_env");
        GLYPH_ASSET.put("☠", "ghs_toxic");
        GLYPH_ASSET.put("HH", "ghs_hh");
        GLYPH_ASSET.put("☣", "ghs_bio");
        GLYPH_ASSET.put("CW", "ghs_cw");
        GLYPH_ASSET.put("☢", "ghs_rad");
    }
    public static void init(android.content.Context c) { sCtx = c.getApplicationContext(); }

    private static android.graphics.Bitmap glyphBitmap(String glyph) {
        if (sCtx == null) return null;
        String res = GLYPH_ASSET.get(glyph);
        if (res == null) return null;
        android.graphics.Bitmap bm = sGlyphs.get(res);
        if (bm == null) {
            int id = sCtx.getResources().getIdentifier(res, "drawable", sCtx.getPackageName());
            if (id == 0) return null;
            bm = android.graphics.BitmapFactory.decodeResource(sCtx.getResources(), id);
            sGlyphs.put(res, bm);
        }
        return bm;
    }

    private static void drawGlyphBitmap(Canvas canvas, android.graphics.Bitmap bm,
                                        float cx, float cy, float r) {
        float box = r * 0.52f;
        float scale = Math.min(box / bm.getWidth(), box / bm.getHeight());
        float dw = bm.getWidth() * scale, dh = bm.getHeight() * scale;
        Paint bp = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        android.graphics.RectF dst = new android.graphics.RectF(
                cx - dw / 2, cy - dh / 2, cx + dw / 2, cy + dh / 2);
        canvas.drawBitmap(bm, null, dst, bp);
    }

    /** Icon for the picker rows: image glyph scaled into a square, or text glyph rendered. */
    public static android.graphics.Bitmap pickerIcon(android.content.Context c, String glyph, int sizePx) {
        android.graphics.Bitmap src = glyphBitmap(glyph);
        android.graphics.Bitmap out = android.graphics.Bitmap.createBitmap(sizePx, sizePx,
                android.graphics.Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(out);
        if (src != null) {
            float pad = sizePx * 0.08f;
            float avail = sizePx - 2 * pad;
            float scale = Math.min(avail / src.getWidth(), avail / src.getHeight());
            float dw = src.getWidth() * scale, dh = src.getHeight() * scale;
            Paint bp = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            cv.drawBitmap(src, null, new android.graphics.RectF(
                    (sizePx - dw) / 2, (sizePx - dh) / 2,
                    (sizePx + dw) / 2, (sizePx + dh) / 2), bp);
        } else {
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(0xFF1B1B1B);
            p.setTextAlign(Paint.Align.CENTER);
            p.setFakeBoldText(true);
            p.setTextSize(sizePx * 0.55f);
            float baseline = sizePx / 2f + p.getTextSize() * 0.35f;
            cv.drawText(glyph, sizePx / 2f, baseline, p);
            if ("W".equals(glyph)) {
                float tw = p.measureText("W");
                Paint sp = new Paint(Paint.ANTI_ALIAS_FLAG);
                sp.setColor(0xFF1B1B1B);
                sp.setStrokeWidth(Math.max(2f, sizePx * 0.05f));
                cv.drawLine(sizePx / 2f - tw / 2, sizePx / 2f - p.getTextSize() * 0.1f,
                            sizePx / 2f + tw / 2, sizePx / 2f - p.getTextSize() * 0.1f, sp);
            }
        }
        return out;
    }

    /** Oxidizer — GHS "flame over circle": flame sitting ON a ring (the pictogram's center glyph). */
    private static void drawFlameOverCircle(Canvas canvas, float cx, float cy, float s) {
        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setColor(0xFF1B1B1B);
        fill.setStyle(Paint.Style.FILL);
        Paint strokeP = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokeP.setColor(0xFF1B1B1B);
        strokeP.setStyle(Paint.Style.STROKE);
        strokeP.setStrokeWidth(Math.max(1.5f, s * 0.14f));

        // the circle (ring)
        float ringR = s * 0.33f;
        float cy0 = cy + s * 0.45f;
        canvas.drawCircle(cx, cy0, ringR, strokeP);
        float ringTop = cy0 - ringR;

        // flame resting on top of the ring
        float fh = s * 0.95f;
        float fw = s * 0.75f;
        float tipY = ringTop - fh * 0.92f;
        float baseY = ringTop + s * 0.06f;
        Path flame = new Path();
        flame.moveTo(cx, tipY);
        flame.cubicTo(cx + fw * 0.20f, tipY + fh * 0.35f,
                      cx + fw * 0.42f, tipY + fh * 0.60f,
                      cx + fw * 0.28f, tipY + fh * 0.82f);
        flame.quadTo(cx + fw * 0.14f, baseY, cx, baseY);
        flame.quadTo(cx - fw * 0.14f, baseY, cx - fw * 0.28f, tipY + fh * 0.82f);
        flame.cubicTo(cx - fw * 0.42f, tipY + fh * 0.60f,
                      cx - fw * 0.20f, tipY + fh * 0.35f,
                      cx, tipY);
        flame.close();
        canvas.drawPath(flame, fill);
    }

    /** Explosive — GHS exploding-bomb glyph: sphere with radiating burst rays. */
    private static void drawExplodingBomb(Canvas canvas, float cx, float cy, float s) {
        Paint strokeP = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokeP.setColor(0xFF1B1B1B);
        strokeP.setStyle(Paint.Style.STROKE);
        strokeP.setStrokeWidth(Math.max(1.5f, s * 0.11f));
        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setColor(0xFF1B1B1B);
        fill.setStyle(Paint.Style.FILL);

        float cyy = cy + s * 0.10f;
        float rr = s * 0.30f;
        canvas.drawCircle(cx, cyy, rr, fill);
        // burst rays
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2 * i / 8.0 + Math.PI / 8.0;
            float x0 = cx + (float) Math.cos(a) * rr * 1.12f;
            float y0 = cyy + (float) Math.sin(a) * rr * 1.12f;
            float x1 = cx + (float) Math.cos(a) * rr * 1.65f;
            float y1 = cyy + (float) Math.sin(a) * rr * 1.65f;
            canvas.drawLine(x0, y0, x1, y1, strokeP);
        }
    }

    /** Compressed gas — GHS gas-cylinder glyph. */
    private static void drawGasCylinder(Canvas canvas, float cx, float cy, float s) {
        Paint strokeP = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokeP.setColor(0xFF1B1B1B);
        strokeP.setStyle(Paint.Style.STROKE);
        strokeP.setStrokeWidth(Math.max(1.5f, s * 0.11f));
        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setColor(0xFF1B1B1B);
        fill.setStyle(Paint.Style.FILL);

        float capTop = cy - s * 0.62f;
        // valve knob
        canvas.drawRect(cx - s * 0.05f, capTop - s * 0.10f, cx + s * 0.05f, capTop + s * 0.02f, fill);
        // cap
        canvas.drawRect(cx - s * 0.12f, capTop + s * 0.02f, cx + s * 0.12f, capTop + s * 0.16f, fill);
        // shoulder + body (rounded bottom)
        float bodyTop = capTop + s * 0.16f;
        float bodyBottom = cy + s * 0.58f;
        float halfW = s * 0.21f;
        Path body = new Path();
        body.moveTo(cx - halfW * 0.45f, bodyTop);                 // narrow neck
        body.quadTo(cx + halfW, bodyTop + s * 0.22f, cx + halfW, bodyTop + s * 0.40f);
        body.lineTo(cx + halfW, bodyBottom - s * 0.12f);
        body.quadTo(cx + halfW, bodyBottom, cx + halfW * 0.6f, bodyBottom);
        body.lineTo(cx - halfW * 0.6f, bodyBottom);
        body.quadTo(cx - halfW, bodyBottom, cx - halfW, bodyBottom - s * 0.12f);
        body.lineTo(cx - halfW, bodyTop + s * 0.40f);
        body.quadTo(cx - halfW, bodyTop + s * 0.22f, cx - halfW * 0.45f, bodyTop);
        body.close();
        canvas.drawPath(body, strokeP);
    }

    // quad index: 0=top, 1=right, 2=bottom, 3=left
    private static Path quadPath(float cx, float cy, float r, int q) {
        float d = r / 2f;
        Path p = new Path();
        switch (q) {
            case 0: p.moveTo(cx, cy - r); p.lineTo(cx + d, cy - d); p.lineTo(cx, cy); p.lineTo(cx - d, cy - d); break;
            case 1: p.moveTo(cx + d, cy - d); p.lineTo(cx + r, cy); p.lineTo(cx + d, cy + d); p.lineTo(cx, cy); break;
            case 2: p.moveTo(cx, cy); p.lineTo(cx + d, cy + d); p.lineTo(cx, cy + r); p.lineTo(cx - d, cy + d); break;
            default: p.moveTo(cx - d, cy - d); p.lineTo(cx, cy); p.lineTo(cx - d, cy + d); p.lineTo(cx - r, cy); break;
        }
        p.close();
        return p;
    }

    private static void drawQuadPoly(Canvas canvas, float cx, float cy, float r, int q, int color) {
        Paint f = new Paint(Paint.ANTI_ALIAS_FLAG);
        f.setColor(color);
        f.setStyle(Paint.Style.FILL);
        canvas.drawPath(quadPath(cx, cy, r, q), f);
    }

    private static Path diamondPath(float cx, float cy, float r) {
        Path p = new Path();
        p.moveTo(cx, cy - r); p.lineTo(cx + r, cy); p.lineTo(cx, cy + r); p.lineTo(cx - r, cy);
        p.close();
        return p;
    }

    /** centroid-ish anchor per quadrant: 0=top,1=right,2=bottom,3=left */
    public static float[][] quadCentroids(float cx, float cy, float r) {
        float d = r / 2f;
        return new float[][] {
            { cx,            cy - d },        // top
            { cx + d,        cy },            // right
            { cx,            cy + d },        // bottom
            { cx - d,        cy },            // left
        };
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_UP) {
            float x = ev.getX() - getWidth() / 2f;
            float y = ev.getY() - getHeight() / 2f;
            float r = Math.min(getWidth(), getHeight()) / 2f - stroke.getStrokeWidth() * 2f;
            if (Math.abs(x) + Math.abs(y) <= r) {
                int q;
                if (y < 0 && Math.abs(x) <= -y) q = NfpaData.Q_FLAM;        // top red
                else if (y > 0 && Math.abs(x) <= y) q = NfpaData.Q_SPECIAL; // bottom white
                else if (x < 0 && Math.abs(y) <= -x) q = NfpaData.Q_HEALTH; // left blue
                else q = NfpaData.Q_INST;                                   // right yellow
                if (listener != null) listener.onQuadrantTap(q);
                return true;
            }
        }
        return super.onTouchEvent(ev);
    }
}
