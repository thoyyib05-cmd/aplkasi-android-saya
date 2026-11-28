package com.mrparfum.kasir;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/** Menggambar laporan penjualan ke PDF ukuran A4. Developed by Eko Juli Rahmawanto. */
final class PdfReport {

    private static final int W = 595, H = 842, M = 36;
    private static final float FOOTER_Y = H - 44;
    private static final int GOLD = Color.rgb(212, 175, 55);
    private static final int GOLD_HI = Color.rgb(246, 221, 132);
    private static final int GOLD_DK = Color.rgb(140, 108, 24);
    private static final int INK = Color.rgb(28, 24, 16);
    private static final int MUTED = Color.rgb(120, 110, 90);
    private static final int ZEBRA = Color.rgb(250, 246, 234);
    private static final int TOTAL_BG = Color.rgb(241, 230, 196);
    private static final int BLACK = Color.rgb(11, 10, 8);

    private static final Typeface SERIF_B = Typeface.create(Typeface.SERIF, Typeface.BOLD);
    private static final Typeface SERIF_I = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC);
    private static final Typeface SANS = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL);
    private static final Typeface SANS_B = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD);

    private Context ctx;
    private JSONObject d;
    private Bitmap logo;
    private PdfDocument doc;
    private PdfDocument.Page page;
    private Canvas c;
    private float y;
    private int pageNo = 0;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    static File create(Context ctx, JSONObject data) throws Exception {
        PdfReport r = new PdfReport();
        r.ctx = ctx;
        r.d = data;
        return r.build();
    }

    private File build() throws Exception {
        try (InputStream in = ctx.getAssets().open("logo.png")) {
            logo = BitmapFactory.decodeStream(in);
        }
        doc = new PdfDocument();
        newPage(true);

        drawTitle();
        drawSummary();

        JSONArray secs = d.optJSONArray("sections");
        if (secs != null) {
            for (int i = 0; i < secs.length(); i++) {
                drawTable(secs.getJSONObject(i));
            }
        }
        drawNote();
        drawSignature();
        finishPage();

        File dir = new File(ctx.getCacheDir(), "reports");
        if (!dir.exists()) dir.mkdirs();
        File[] old = dir.listFiles();
        if (old != null) for (File f : old) f.delete();
        File out = new File(dir, d.optString("fileName", "Laporan_MR_PARFUM.pdf"));
        try (FileOutputStream fos = new FileOutputStream(out)) {
            doc.writeTo(fos);
        }
        doc.close();
        return out;
    }

    // ---------------------------------------------------------------- halaman

    private void newPage(boolean first) {
        if (page != null) finishPage();
        pageNo++;
        PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(W, H, pageNo).create();
        page = doc.startPage(info);
        c = page.getCanvas();
        c.drawColor(Color.WHITE);
        if (first) drawFullHeader();
        else drawSmallHeader();
    }

    private void finishPage() {
        p.setShader(null);
        p.setColor(GOLD);
        p.setStrokeWidth(0.8f);
        c.drawLine(M, FOOTER_Y, W - M, FOOTER_Y, p);
        text(d.optString("copyright", ""), M, FOOTER_Y + 14, 7.5f, SANS, MUTED, Paint.Align.LEFT);
        text("Halaman " + pageNo, W - M, FOOTER_Y + 14, 7.5f, SANS_B, MUTED, Paint.Align.RIGHT);
        text(d.optString("address", ""), M, FOOTER_Y + 25, 6.8f, SANS, MUTED, Paint.Align.LEFT);
        doc.finishPage(page);
        page = null;
    }

    private void goldRule(float top, float h) {
        p.setShader(new LinearGradient(0, top, W, top + h,
                new int[]{GOLD_DK, GOLD_HI, GOLD, GOLD_DK}, null, Shader.TileMode.CLAMP));
        c.drawRect(0, top, W, top + h, p);
        p.setShader(null);
    }

    private void drawFullHeader() {
        float hh = 122;
        p.setColor(BLACK);
        c.drawRect(0, 0, W, hh, p);
        // kilau diagonal
        p.setShader(new LinearGradient(0, 0, W * 0.6f, hh,
                new int[]{Color.argb(60, 255, 240, 200), Color.argb(0, 255, 255, 255)}, null, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, W, hh, p);
        p.setShader(null);
        goldRule(hh, 4);

        if (logo != null) c.drawBitmap(logo, null, new RectF(M - 8, 10, M + 94, 112), p);
        float tx = M + 108;
        text(d.optString("store", "MR. PARFUM"), tx, 46, 26, SERIF_B, GOLD, Paint.Align.LEFT);
        text(d.optString("tagline", ""), tx, 64, 11.5f, SERIF_I, GOLD_HI, Paint.Align.LEFT);
        List<String> addr = wrap(d.optString("address", ""), 8.5f, SANS, W - M - tx);
        float ay = 82;
        for (String line : addr) {
            text(line, tx, ay, 8.5f, SANS, Color.rgb(216, 204, 176), Paint.Align.LEFT);
            ay += 11;
        }
        y = hh + 4 + 26;
    }

    private void drawSmallHeader() {
        float hh = 42;
        p.setColor(BLACK);
        c.drawRect(0, 0, W, hh, p);
        goldRule(hh, 2.5f);
        if (logo != null) c.drawBitmap(logo, null, new RectF(M - 4, 5, M + 28, 37), p);
        text(d.optString("store", "MR. PARFUM"), M + 36, 26, 13, SERIF_B, GOLD, Paint.Align.LEFT);
        text(d.optString("title", ""), W - M, 26, 8.5f, SANS_B, GOLD_HI, Paint.Align.RIGHT);
        y = hh + 24;
    }

    private void ensure(float need) {
        if (y + need > FOOTER_Y - 12) newPage(false);
    }

    // ---------------------------------------------------------------- isi

    private void drawTitle() {
        text(d.optString("title", "LAPORAN PENJUALAN"), M, y, 16, SANS_B, INK, Paint.Align.LEFT);
        y += 16;
        for (String line : wrap("Periode: " + d.optString("period", ""), 10, SANS_B, W - 2 * M)) {
            text(line, M, y, 10, SANS_B, GOLD_DK, Paint.Align.LEFT);
            y += 13;
        }
        text("Dicetak: " + d.optString("printed", ""), M, y, 9, SANS, MUTED, Paint.Align.LEFT);
        y += 16;
    }

    private void drawSummary() throws Exception {
        JSONArray s = d.optJSONArray("summary");
        if (s == null || s.length() == 0) return;
        int cols = 3;
        float gap = 8, cw = (W - 2 * M - gap * (cols - 1)) / cols, ch = 46;
        for (int i = 0; i < s.length(); i++) {
            int col = i % cols;
            if (col == 0) {
                if (i > 0) y += ch + gap;
                ensure(ch + 4);
            }
            JSONArray kv = s.getJSONArray(i);
            float x = M + col * (cw + gap);
            RectF r = new RectF(x, y, x + cw, y + ch);
            p.setStyle(Paint.Style.FILL);
            p.setColor(i == 0 ? BLACK : ZEBRA);
            c.drawRoundRect(r, 6, 6, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(0.9f);
            p.setColor(GOLD);
            c.drawRoundRect(r, 6, 6, p);
            p.setStyle(Paint.Style.FILL);
            text(kv.optString(0), x + 9, y + 16, 8, SANS, i == 0 ? GOLD_HI : MUTED, Paint.Align.LEFT);
            String v = fit(kv.optString(1), 12.5f, SANS_B, cw - 18);
            text(v, x + 9, y + 35, 12.5f, SANS_B, i == 0 ? GOLD : INK, Paint.Align.LEFT);
        }
        y += ch + 22;
    }

    private void drawTable(JSONObject sec) throws Exception {
        JSONArray cols = sec.getJSONArray("cols");
        JSONArray w = sec.getJSONArray("w");
        JSONArray al = sec.getJSONArray("align");
        JSONArray rows = sec.getJSONArray("rows");
        JSONArray total = sec.optJSONArray("total");
        int n = cols.length();
        float tw = W - 2 * M;
        float[] xs = new float[n + 1];
        xs[0] = M;
        for (int i = 0; i < n; i++) xs[i + 1] = xs[i] + (float) w.getDouble(i) * tw;
        float rh = 17, hh = 19;

        ensure(22 + hh + rh * Math.min(3, Math.max(1, rows.length())));
        p.setColor(GOLD);
        c.drawRect(M, y - 9, M + 3, y + 2, p);
        text(sec.optString("title"), M + 8, y, 11, SANS_B, INK, Paint.Align.LEFT);
        y += 10;
        header(cols, al, xs, hh);

        if (rows.length() == 0) {
            text(sec.optString("empty", "-"), M + 6, y + 12, 9, SANS, MUTED, Paint.Align.LEFT);
            y += rh + 18;
            return;
        }
        for (int r = 0; r < rows.length(); r++) {
            if (y + rh > FOOTER_Y - 12) {
                newPage(false);
                text(sec.optString("title") + " (lanjutan)", M, y, 10, SANS_B, INK, Paint.Align.LEFT);
                y += 8;
                header(cols, al, xs, hh);
            }
            if (r % 2 == 1) {
                p.setColor(ZEBRA);
                c.drawRect(M, y, M + tw, y + rh, p);
            }
            row(rows.getJSONArray(r), al, xs, rh, SANS, INK);
            y += rh;
        }
        if (total != null) {
            if (y + rh > FOOTER_Y - 12) newPage(false);
            p.setColor(TOTAL_BG);
            c.drawRect(M, y, M + tw, y + rh + 2, p);
            row(total, al, xs, rh + 2, SANS_B, INK);
            y += rh + 2;
        }
        p.setColor(GOLD);
        p.setStrokeWidth(0.8f);
        c.drawLine(M, y, M + tw, y, p);
        y += 22;
    }

    private void header(JSONArray cols, JSONArray al, float[] xs, float hh) {
        p.setColor(GOLD);
        c.drawRect(xs[0], y, xs[xs.length - 1], y + hh, p);
        row(cols, al, xs, hh, SANS_B, BLACK);
        y += hh;
    }

    private void row(JSONArray cells, JSONArray al, float[] xs, float h, Typeface tf, int color) {
        float size = 8.6f;
        for (int i = 0; i < cells.length() && i < xs.length - 1; i++) {
            float x0 = xs[i] + 4, x1 = xs[i + 1] - 4, cw = x1 - x0;
            String s = fit(cells.optString(i), size, tf, cw);
            String a = al.optString(i, "L");
            float by = y + h / 2 + size * 0.35f;
            if ("R".equals(a)) text(s, x1, by, size, tf, color, Paint.Align.RIGHT);
            else if ("C".equals(a)) text(s, (x0 + x1) / 2, by, size, tf, color, Paint.Align.CENTER);
            else text(s, x0, by, size, tf, color, Paint.Align.LEFT);
        }
    }

    private void drawNote() {
        String note = d.optString("note", "");
        if (note.isEmpty()) return;
        List<String> lines = wrap(note, 8.5f, SANS, W - 2 * M);
        ensure(lines.size() * 11 + 14);
        text("Catatan:", M, y, 8.5f, SANS_B, MUTED, Paint.Align.LEFT);
        y += 11;
        for (String l : lines) {
            text(l, M, y, 8.5f, SANS, MUTED, Paint.Align.LEFT);
            y += 11;
        }
        y += 16;
    }

    private void drawSignature() {
        ensure(100);
        float lx = M + 70, rx = W - M - 90;
        text("Mengetahui,", lx, y + 14, 9.5f, SANS, INK, Paint.Align.CENTER);
        text(d.optString("city", ""), rx, y, 9.5f, SANS, INK, Paint.Align.CENTER);
        text("Dibuat oleh,", rx, y + 14, 9.5f, SANS, INK, Paint.Align.CENTER);
        float ly = y + 70;
        p.setColor(INK);
        p.setStrokeWidth(0.7f);
        c.drawLine(lx - 65, ly, lx + 65, ly, p);
        c.drawLine(rx - 65, ly, rx + 65, ly, p);
        text("Pemilik Toko", lx, ly + 13, 9, SANS_B, INK, Paint.Align.CENTER);
        text("Kasir " + d.optString("store", "MR. PARFUM"), rx, ly + 13, 9, SANS_B, INK, Paint.Align.CENTER);
        y = ly + 24;
    }

    // ---------------------------------------------------------------- utilitas teks

    private void text(String s, float x, float by, float size, Typeface tf, int color, Paint.Align align) {
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        p.setTypeface(tf);
        p.setTextSize(size);
        p.setColor(color);
        p.setTextAlign(align);
        c.drawText(s, x, by, p);
        p.setTextAlign(Paint.Align.LEFT);
    }

    private String fit(String s, float size, Typeface tf, float maxW) {
        p.setTypeface(tf);
        p.setTextSize(size);
        if (p.measureText(s) <= maxW) return s;
        String t = s;
        while (t.length() > 0 && p.measureText(t + "…") > maxW) t = t.substring(0, t.length() - 1);
        return t + "…";
    }

    private List<String> wrap(String s, float size, Typeface tf, float maxW) {
        p.setTypeface(tf);
        p.setTextSize(size);
        List<String> out = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : s.split(" ")) {
            String test = line.length() == 0 ? word : line + " " + word;
            if (p.measureText(test) > maxW && line.length() > 0) {
                out.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(test);
            }
        }
        if (line.length() > 0) out.add(line.toString());
        return out;
    }
}
