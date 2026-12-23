package io.github.solenopsis.nfpadiamond;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.print.PrintManager;
import android.graphics.Color;
import android.graphics.pdf.PdfDocument;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.style.StrikethroughSpan;
import android.widget.Toast;

import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity implements DiamondView.OnQuadrantTapListener {

    private DiamondView diamond;
    private LinearLayout panel;
    private TextView summary;
    private FrameLayout center;
    private ListView plaqueList;
    private Button modeToggle;
    private boolean showingPlaques = true;   // plaques replace the diamond on screen by default
    private final java.util.HashMap<String, android.graphics.Bitmap> plaqueCache =
            new java.util.HashMap<String, android.graphics.Bitmap>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DiamondView.init(getApplicationContext());

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (getResources().getDisplayMetrics().density * 16);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("NFPA 704 Diamond Decoder");
        title.setTextSize(22);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Tap any quadrant, then pick its rating or symbol.");
        sub.setTextSize(13);
        sub.setGravity(Gravity.CENTER);
        root.addView(sub);

        // center area: NFPA diamond OR hazmat plaque browser
        center = new FrameLayout(this);
        diamond = new DiamondView(this);
        diamond.setListener(this);
        center.addView(diamond, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        plaqueList = new ListView(this);
        plaqueList.setAdapter(new PlaqueAdapter());
        plaqueList.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
            public void onItemClick(android.widget.AdapterView<?> p, View v, int pos, long id) {
                showPlaqueDialog(pos);
            }
        });
        center.addView(plaqueList, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(center, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

        modeToggle = mkButton("Show NFPA Diamond");
        modeToggle.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                showingPlaques = !showingPlaques;
                applyMode();
            }
        });
        root.addView(modeToggle, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        summary = new TextView(this);
        summary.setTextSize(14);
        summary.setTypeface(Typeface.DEFAULT_BOLD);
        summary.setGravity(Gravity.CENTER);
        summary.setPadding(0, pad / 2, 0, pad / 2);
        root.addView(summary);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        Button clear = mkButton("Clear");
        clear.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                diamond.getSelection().clearAll();
                diamond.getSelection().quadrant = -1;
                diamond.refresh();
                updatePanel();
            }
        });
        Button print = mkButton("Print / Save PDF");
        print.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { doPrint(); }
        });
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bp.setMargins(4, 0, 4, 0);
        buttons.addView(clear, bp);
        buttons.addView(print, bp);
        root.addView(buttons);

        ScrollView scroller = new ScrollView(this);
        scroller.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (getResources().getDisplayMetrics().density * 230)));
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        scroller.addView(panel);
        root.addView(scroller);

        TextView disc = new TextView(this);
        disc.setText(NfpaData.DISCLAIMER);
        disc.setTextSize(10);
        disc.setTextColor(Color.GRAY);
        disc.setPadding(0, pad / 2, 0, 0);
        root.addView(disc);

        setContentView(root);
        applyMode();
        updatePanel();
    }

    private void applyMode() {
        plaqueList.setVisibility(showingPlaques ? View.VISIBLE : View.GONE);
        diamond.setVisibility(showingPlaques ? View.GONE : View.VISIBLE);
        summary.setVisibility(showingPlaques ? View.GONE : View.VISIBLE);
        panel.setVisibility(showingPlaques ? View.GONE : View.VISIBLE);
        modeToggle.setText(showingPlaques ? "Show NFPA Diamond" : "Show Hazmat Plaques");
    }

    // ---- hazmat plaque browser ----
    private android.graphics.Bitmap plaqueIcon(String res) {
        android.graphics.Bitmap bm = plaqueCache.get(res);
        if (bm != null) return bm;
        int id = getResources().getIdentifier(res, "drawable", getPackageName());
        if (id == 0) return null;
        android.graphics.BitmapFactory.Options o = new android.graphics.BitmapFactory.Options();
        o.inSampleSize = 2;
        bm = android.graphics.BitmapFactory.decodeResource(getResources(), id, o);
        plaqueCache.put(res, bm);
        return bm;
    }

    private class PlaqueAdapter extends android.widget.BaseAdapter {
        public int getCount() { return HazmatData.PLAQUES.length; }
        public Object getItem(int pos) { return HazmatData.PLAQUES[pos]; }
        public long getItemId(int pos) { return pos; }
        public View getView(int pos, View convert, ViewGroup parent) {
            LinearLayout row = new LinearLayout(MainActivity.this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(dp(6), dp(4), dp(6), dp(4));
            row.setGravity(Gravity.CENTER_VERTICAL);
            String[] e = HazmatData.PLAQUES[pos];
            int side = dp(56);
            ImageView iv = new ImageView(MainActivity.this);
            android.graphics.Bitmap bm = plaqueIcon(e[0]);
            if (bm != null) iv.setImageBitmap(bm);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(side, side);
            ilp.setMargins(0, 0, dp(8), 0);
            row.addView(iv, ilp);
            LinearLayout col = new LinearLayout(MainActivity.this);
            col.setOrientation(LinearLayout.VERTICAL);
            TextView t = new TextView(MainActivity.this);
            t.setText(e[1]);
            t.setTextSize(14);
            t.setTextColor(0xFF1B1B1B);
            TextView c = new TextView(MainActivity.this);
            c.setText(e[2]);
            c.setTextSize(11);
            c.setTextColor(0xFF777777);
            col.addView(t); col.addView(c);
            row.addView(col, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            return row;
        }
    }

    private void showPlaqueDialog(int pos) {
        String[] e = HazmatData.PLAQUES[pos];
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(16);
        box.setPadding(pad, pad, pad, pad);
        ImageView iv = new ImageView(this);
        int id = getResources().getIdentifier(e[0], "drawable", getPackageName());
        if (id != 0) iv.setImageResource(id);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(220));
        ilp.gravity = Gravity.CENTER_HORIZONTAL;
        box.addView(iv, ilp);
        TextView t = new TextView(this);
        t.setText(e[1] + "\n\n" + e[2] + " — standard US DOT hazmat marking. Division/meaning per 49 CFR; " +
                "response guidance from the ERG.\n\nCould likely be (general): " + e[3] +
                "\n\nGuidance: " + e[4] +
                "\n\nAlways verify against the shipping papers/placard.");
        t.setTextSize(13);
        t.setPadding(0, dp(10), 0, 0);
        ScrollView sv = new ScrollView(this);
        sv.addView(t);
        box.addView(sv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(150)));
        new AlertDialog.Builder(this)
                .setTitle("Hazmat " + e[2])
                .setView(box)
                .setPositiveButton("Close", null)
                .show();
    }

    private Button mkButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        return b;
    }

    // ---- quadrant tap -> picker dialog ----
    @Override
    public void onQuadrantTap(final int quadrant) {
        final DiamondView.Sel sel = diamond.getSelection();
        sel.quadrant = quadrant;
        diamond.refresh();

        if (quadrant == NfpaData.Q_SPECIAL) {
            // image + text rows so the actual glyphs show in the picker
            java.util.ArrayList<Object[]> rows = new java.util.ArrayList<Object[]>();
            rows.add(new Object[]{"—", "— none / clear —"});
            for (int i = 0; i < NfpaData.SPECIALS.length; i++) {
                NfpaData.Special s = NfpaData.SPECIALS[i];
                rows.add(new Object[]{s.glyph,
                        s.glyph + "  " + s.name + (s.standard ? "" : "  (extended)")});
            }
            final java.util.ArrayList<Object[]> fRows = rows;
            android.widget.ListAdapter adapter = new android.widget.BaseAdapter() {
                public int getCount() { return fRows.size(); }
                public Object getItem(int pos) { return fRows.get(pos)[1]; }
                public long getItemId(int pos) { return pos; }
                public View getView(int pos, View convert, ViewGroup parent) {
                    LinearLayout row = new LinearLayout(MainActivity.this);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    int pad = dp(10);
                    row.setPadding(pad, pad / 2, pad, pad / 2);
                    int side = dp(38);
                    ImageView iv = new ImageView(MainActivity.this);
                    String glyph = (String) fRows.get(pos)[0];
                    android.graphics.Bitmap icon = DiamondView.pickerIcon(MainActivity.this, glyph, side);
                    if (icon != null) iv.setImageBitmap(icon);
                    LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(side, side);
                    ilp.setMargins(0, 0, dp(10), 0);
                    row.addView(iv, ilp);
                    TextView tv = new TextView(MainActivity.this);
                    tv.setText((String) fRows.get(pos)[1]);
                    tv.setTextSize(15);
                    tv.setTextColor(0xFF1B1B1B);
                    row.addView(tv, new LinearLayout.LayoutParams(0,
                            ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    return row;
                }
            };
            new AlertDialog.Builder(this)
                .setTitle(NfpaData.QUAD_TITLES[quadrant])
                .setAdapter(adapter, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int which) {
                        sel.special = which == 0 ? null : NfpaData.SPECIALS[which - 1].glyph;
                        diamond.refresh();
                        updatePanel();
                    }
                }).show();
        } else {
            final int rating;
            switch (quadrant) {
                case NfpaData.Q_HEALTH: rating = sel.health; break;
                case NfpaData.Q_FLAM: rating = sel.flam; break;
                default: rating = sel.inst; break;
            }
            String[] labels = new String[NfpaData.NUMERIC_LABELS.length + 1];
            labels[0] = "— blank / clear —";
            System.arraycopy(NfpaData.NUMERIC_LABELS, 0, labels, 1, NfpaData.NUMERIC_LABELS.length);
            new AlertDialog.Builder(this)
                .setTitle(NfpaData.QUAD_TITLES[quadrant] + " — choose rating")
                .setSingleChoiceItems(labels, rating + 1, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int which) {
                        int v = which - 1;
                        switch (quadrant) {
                            case NfpaData.Q_HEALTH: sel.health = v; break;
                            case NfpaData.Q_FLAM: sel.flam = v; break;
                            case NfpaData.Q_INST: sel.inst = v; break;
                        }
                        d.dismiss();
                        diamond.refresh();
                        updatePanel();
                    }
                })
                .setNegativeButton("Close", null)
                .show();
        }
        updatePanel();
    }

    // ---- detail panel ----
    private void updatePanel() {
        panel.removeAllViews();
        DiamondView.Sel sel = diamond.getSelection();
        summary.setText(withStrike(sel.summary(), sel.special));

        // complete placard summary: one section per quadrant, as a table
        addSummaryTable(sel);
        addDivider();

        if (sel.quadrant < 0) {
            addPanelText("How to use", 16, true, 0xFF1B1B1B);
            addBullet("Blue (left) = HEALTH · Red (top) = FLAMMABILITY");
            addBullet("Yellow (right) = INSTABILITY · White (bottom) = SPECIAL hazard");
            addBullet("Tap a quadrant (or a table row) to set its value.");
            addBullet("Quick scale: 0 none · 1 slight · 2 moderate · 3 serious · 4 severe");
            return;
        }

        addPanelText("Selected quadrant details", 14, true, 0xFF555555);
        int q = sel.quadrant;
        if (q == NfpaData.Q_SPECIAL) {
            if (sel.special == null) {
                addPanelText("SPECIAL (White) — blank", 16, true, 0xFF1B1B1B);
                addBullet("No special hazard designated on this placard.");
                return;
            }
            NfpaData.Special s = null;
            for (NfpaData.Special cand : NfpaData.SPECIALS)
                if (cand.glyph.equals(sel.special)) { s = cand; break; }
            if (s == null) return;
            addPanelText(withStrike(s.glyph + "  " + s.name + (s.standard ? "" : "   (facility-added, not in NFPA 704:2001)"), s.glyph),
                    16, true, 0xFF1B1B1B);
            addPanelText("What it means", 13, true, 0xFF555555);
            addPanelText(s.meaning, 14, false, 0xFF1B1B1B);
            addSection("Hazards", s.hazards);
            addSection("Be aware of", s.aware);
            addSection("How to proceed", s.proceed);
            addNumbered(NfpaSafety.forSpecial(sel.special));
            if (s.examples != null) addSection("Could likely be (general)", s.examples);
        } else {
            int rating;
            switch (q) {
                case NfpaData.Q_HEALTH: rating = sel.health; break;
                case NfpaData.Q_FLAM: rating = sel.flam; break;
                default: rating = sel.inst; break;
            }
            addPanelText(NfpaData.QUAD_TITLES[q], 15, true, 0xFF555555);
            if (rating < 0) {
                addPanelText("Blank — tap the quadrant to set a rating.", 14, false, 0xFF1B1B1B);
                return;
            }
            NfpaData.Info info = NfpaData.infoFor(q, rating);
            addPanelText(info.title, 16, true, 0xFF1B1B1B);
            addPanelText("What it means", 13, true, 0xFF555555);
            addPanelText(info.meaning, 14, false, 0xFF1B1B1B);
            addSection("Hazards", info.hazards);
            addSection("Be aware of", info.aware);
            addSection("How to proceed", info.proceed);
            addNumbered(NfpaSafety.forNumeric(q, rating));
            addSection("Could likely be (general)", info.examples);
        }
        addPanelText(NfpaData.DISCLAIMER, 10, false, Color.GRAY);
    }

    // ---- complete placard summary table (one section per quadrant) ----
    private static final String[] HEALTH_SHORT = {"Normal material", "Slight hazard", "Hazardous", "Serious hazard", "Deadly"};
    private static final String[] FLAM_SHORT   = {"Will not burn", "FP ≥ 93 °C (200 °F)", "FP 38–93 °C", "FP < 38 °C", "FP < 23 °C & BP < 38 °C"};
    private static final String[] INST_SHORT   = {"Normally stable", "Unstable if heated", "Violent change possible", "May detonate (shock/heat)", "May detonate"};

    private void addSummaryTable(DiamondView.Sel sel) {
        addPanelText("Complete placard summary", 15, true, 0xFF1B1B1B);

        LinearLayout header = tableRow();
        header.addView(cell("Quadrant", true, Color.DKGRAY, 0.32f));
        header.addView(cell("Value", true, Color.DKGRAY, 0.15f));
        header.addView(cell("Meaning", true, Color.DKGRAY, 0.53f));
        panel.addView(header);

        String specialGlyph = sel.special == null ? "—" : sel.special;
        String specialName = "— blank —";
        if (sel.special != null) {
            for (NfpaData.Special sp : NfpaData.SPECIALS)
                if (sp.glyph.equals(sel.special)) { specialName = sp.name; break; }
        }
        String[][] rows = {
            {"HEALTH (Blue)",      sel.health < 0 ? "—" : String.valueOf(sel.health),
                                   sel.health < 0 ? "— blank —" : HEALTH_SHORT[sel.health]},
            {"FLAMMABILITY (Red)", sel.flam < 0 ? "—" : String.valueOf(sel.flam),
                                   sel.flam < 0 ? "— blank —" : FLAM_SHORT[sel.flam]},
            {"INSTABILITY (Yel.)", sel.inst < 0 ? "—" : String.valueOf(sel.inst),
                                   sel.inst < 0 ? "— blank —" : INST_SHORT[sel.inst]},
            {"SPECIAL (White)",    specialGlyph, specialName},
        };
        int[] quadColors = {0xFF1565C0, 0xFFD32F2F, 0xFFB26A00, 0xFF1B1B1B};
        for (int i = 0; i < 4; i++) {
            LinearLayout row = tableRow();
            row.addView(cell(rows[i][0], true, quadColors[i], 0.32f));
            row.addView(cell(withStrike(rows[i][1], sel.special), true, 0xFF1B1B1B, 0.15f));
            row.addView(cell(withStrike(rows[i][2], sel.special), false, 0xFF1B1B1B, 0.53f));
            final int quadrant = i;
            row.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { onQuadrantTap(quadrant); }
            });
            panel.addView(row);
        }
    }

    private LinearLayout tableRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        int pad4 = dp(3);
        row.setPadding(0, pad4, 0, pad4);
        return row;
    }

    private TextView cell(CharSequence s, boolean bold, int color, float weight) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(12);
        t.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        t.setTextColor(color);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, weight);
        t.setLayoutParams(lp);
        return t;
    }

    private void addDivider() {
        View v = new View(this);
        v.setBackgroundColor(0xFFCCCCCC);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        lp.setMargins(0, dp(6), 0, dp(6));
        v.setLayoutParams(lp);
        panel.addView(v);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    /** Water-reactive "W" gets a real full-width strikethrough (font combining chars are unreliable). */    private static CharSequence withStrike(String base, String glyph) {
        if (glyph == null || !"W".equals(glyph)) return base;
        int idx = base.lastIndexOf('W');
        if (idx < 0) return base;
        SpannableString ss = new SpannableString(base);
        ss.setSpan(new StrikethroughSpan(), idx, idx + 1, 0);
        return ss;
    }

    private void addPanelText(CharSequence s, float size, boolean bold, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        t.setTextColor(color);
        panel.addView(t);
    }

    private void addSection(String header, String[] bullets) {
        if (bullets == null || bullets.length == 0) return;
        addPanelText(header, 13, true, 0xFF555555);
        for (String b : bullets) addBullet(b);
    }

    private void addBullet(String s) {
        addPanelText("•  " + s, 14, false, 0xFF1B1B1B);
    }

    private void addNumbered(String[] steps) {
        if (steps == null) return;
        addPanelText("Safety instructions", 13, true, 0xFF555555);
        for (int i = 0; i < steps.length; i++)
            addPanelText((i + 1) + ".  " + steps[i], 14, false, 0xFF1B1B1B);
    }

    // ---- printing ----
    private void doPrint() {
        PrintManager pm = getSystemService(PrintManager.class);
        if (pm == null) {
            Toast.makeText(this, "Printing unavailable on this device", Toast.LENGTH_SHORT).show();
            return;
        }
        PrintAttributes attrs = new PrintAttributes.Builder()
                .setMediaSize(new PrintAttributes.MediaSize("ISO_A4", "android", 8270, 11690))
                .setResolution(new PrintAttributes.Resolution("pdf", "pdf", 300, 300))
                .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                .build();
        pm.print("NFPA-Placard", new PlacardPrintAdapter(this, diamond.getSelection()), attrs);
    }
}
