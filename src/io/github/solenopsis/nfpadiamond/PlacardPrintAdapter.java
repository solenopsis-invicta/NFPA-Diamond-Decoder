package io.github.solenopsis.nfpadiamond;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.print.pdf.PrintedPdfDocument;

import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Renders a one-page printable placard: diamond + scale legend + current selections. */
public class PlacardPrintAdapter extends PrintDocumentAdapter {

    private final Context ctx;
    private final DiamondView.Sel sel;
    private int pageWidth = 595, pageHeight = 842; // A4 points fallback

    public PlacardPrintAdapter(Context ctx, DiamondView.Sel sel) {
        this.ctx = ctx;
        this.sel = sel;
        DiamondView.init(ctx);
    }

    @Override
    public void onLayout(PrintAttributes oldAttributes, PrintAttributes newAttributes,
                         CancellationSignal ct, LayoutResultCallback cb, Bundle extras) {
        if (ct.isCanceled()) { cb.onLayoutCancelled(); return; }
        PrintAttributes.MediaSize ms = newAttributes.getMediaSize();
        if (ms != null) {
            pageWidth = (int) (ms.getWidthMils() * 72f / 1000f);
            pageHeight = (int) (ms.getHeightMils() * 72f / 1000f);
            if (ms.isPortrait() == false) { int t = pageWidth; pageWidth = pageHeight; pageHeight = t; }
        }
        PrintDocumentInfo info = new PrintDocumentInfo.Builder("NFPA-Placard.pdf")
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(1)
                .build();
        cb.onLayoutFinished(info, true);
    }

    @Override
    public void onWrite(PageRange[] pages, ParcelFileDescriptor dest,
                        CancellationSignal ct, WriteResultCallback cb) {
        PdfDocument doc = new PdfDocument();
        PdfDocument.Page page = null;
        try {
            page = doc.startPage(
                    new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create());
            Canvas c = page.getCanvas();
            try {
                drawPlacard(c, pageWidth, pageHeight);
            } catch (Throwable t) {
                android.util.Log.e("PRINTERR", "drawPlacard failed", t);
                cb.onWriteFailed("render: " + t);
                doc.finishPage(page);
                return;
            }
            doc.finishPage(page);
            doc.writeTo(new FileOutputStream(dest.getFileDescriptor()));
            cb.onWriteFinished(new PageRange[]{ PageRange.ALL_PAGES });
        } catch (IOException e) {
            cb.onWriteFailed(e.getMessage());
        } catch (Throwable t) {
            android.util.Log.e("PRINTERR", "onWrite failed", t);
            cb.onWriteFailed(String.valueOf(t));
        } finally {
            try { doc.close(); } catch (Throwable ignored) {}
        }
    }

    private void drawPlacard(Canvas c, int W, int H) {
        float m = 40f;
        c.drawColor(Color.WHITE);

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.BLACK);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        p.setTextSize(22f);
        c.drawText("NFPA 704 Hazard Identification Placard", W / 2f, m + 14f, p);
        p.setTextSize(11f);
        p.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        c.drawText("Blank quadrants = not designated. Ratings meanings below.", W / 2f, m + 32f, p);

        float r = Math.min(W, H) * 0.20f;
        float dcy = m + 55f + r;
        DiamondView.drawDiamond(c, W / 2f, dcy, r, sel, false);

        String[] lines = new String[]{
            "HEALTH (Blue):       0 Normal · 1 Slight · 2 Hazardous · 3 Serious · 4 Deadly",
            "FLAMMABILITY (Red):  0 Will not burn · 1 FP≥93°C · 2 FP 38–93°C · 3 FP<38°C · 4 FP<23°C & BP<38°C",
            "INSTABILITY (Yellow): 0 Stable · 1 Unstable if heated · 2 Violent change possible ·",
            "                                     3 May detonate w/ shock/heat · 4 May detonate",
            "SPECIAL (White):      W Water-reactive · OX Oxidizer · SA Asphyxiant gas (standard symbols)",
            "                     Facility-added/extended: ACID ALK COR CRY ☣ ☠ ☢ EXP GAS IRR ♻"
        };
        p.setTypeface(Typeface.MONOSPACE);
        p.setTextAlign(Paint.Align.LEFT);
        p.setTextSize(10f);
        float y = dcy + r + 26f;
        float yWLine = 0f;
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            while (p.measureText(line) > W - 2 * m && p.getTextSize() > 6f)
                p.setTextSize(p.getTextSize() - 0.5f);
            c.drawText(line, m, y, p);
            if (line.startsWith("SPECIAL")) {
                // hand-drawn full strikethrough across the leading W
                int wi = line.indexOf('W');
                float x0 = m + p.measureText(line.substring(0, wi));
                float x1 = x0 + p.measureText("W");
                Paint strike = new Paint(Paint.ANTI_ALIAS_FLAG);
                strike.setColor(Color.BLACK);
                strike.setStrokeWidth(Math.max(1.2f, p.getTextSize() * 0.09f));
                c.drawLine(x0, y - p.getTextSize() * 0.32f, x1, y - p.getTextSize() * 0.32f, strike);
                yWLine = y;
            }
            y += 15f;
        }

        y += 10f;
        Paint selP = new Paint(Paint.ANTI_ALIAS_FLAG);
        selP.setColor(Color.BLACK);
        selP.setTextAlign(Paint.Align.LEFT);
        selP.setFakeBoldText(true);
        selP.setTextSize(13f);
        String s = "THIS PLACARD:  " + sel.summary();
        while (selP.measureText(s) > W - 2 * m && selP.getTextSize() > 8f)
            selP.setTextSize(selP.getTextSize() - 0.5f);
        c.drawText(s, m, y, selP);
        if ("W".equals(sel.special)) {
            int wi = s.lastIndexOf('W');
            float x0 = m + selP.measureText(s.substring(0, wi));
            float x1 = x0 + selP.measureText("W");
            Paint strike = new Paint(Paint.ANTI_ALIAS_FLAG);
            strike.setColor(Color.BLACK);
            strike.setStrokeWidth(Math.max(1.5f, selP.getTextSize() * 0.09f));
            c.drawLine(x0, y - selP.getTextSize() * 0.32f, x1, y - selP.getTextSize() * 0.32f, strike);
        }
        y += 24f;

        String date = new SimpleDateFormat("'Printed 'yyyy-MM-dd HH:mm", Locale.US)
                .format(new Date());
        Paint foot = new Paint(Paint.ANTI_ALIAS_FLAG);
        foot.setColor(Color.DKGRAY);
        foot.setTextAlign(Paint.Align.LEFT);
        foot.setTextSize(9f);
        c.drawText(date, m, H - m, foot);
        Paint fd = new Paint(foot);
        fd.setTextAlign(Paint.Align.RIGHT);
        c.drawText(NfpaData.DISCLAIMER, W - m, H - m, fd);
    }
}
