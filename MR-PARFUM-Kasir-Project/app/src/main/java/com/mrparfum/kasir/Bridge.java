package com.mrparfum.kasir;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.webkit.JavascriptInterface;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import org.json.JSONObject;

import java.io.File;

/** Jembatan JavaScript -> Android: membuat PDF dan membagikannya ke WhatsApp. */
public class Bridge {

    private final Activity act;

    Bridge(Activity act) {
        this.act = act;
    }

    @JavascriptInterface
    public void toast(final String msg) {
        act.runOnUiThread(() -> Toast.makeText(act, msg, Toast.LENGTH_SHORT).show());
    }

    @JavascriptInterface
    public void sharePdf(final String json, final String target) {
        act.runOnUiThread(() -> {
            try {
                JSONObject data = new JSONObject(json);
                File pdf = PdfReport.create(act, data);
                Uri uri = FileProvider.getUriForFile(act, act.getPackageName() + ".fileprovider", pdf);
                share(uri, target, data.optString("shareText", ""));
            } catch (Exception e) {
                Toast.makeText(act, "Gagal membuat PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void share(Uri uri, String target, String text) {
        Intent base = new Intent(Intent.ACTION_SEND);
        base.setType("application/pdf");
        base.putExtra(Intent.EXTRA_STREAM, uri);
        if (text != null && !text.isEmpty()) {
            base.putExtra(Intent.EXTRA_TEXT, text);
        }
        base.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        if ("wa".equals(target)) {
            String[] pkgs = {"com.whatsapp", "com.whatsapp.w4b"};
            for (String p : pkgs) {
                try {
                    Intent wa = new Intent(base);
                    wa.setPackage(p);
                    act.startActivity(wa);
                    return;
                } catch (ActivityNotFoundException ignored) {
                    // coba paket berikutnya
                }
            }
            Toast.makeText(act, "WhatsApp tidak ditemukan, pilih aplikasi lain", Toast.LENGTH_LONG).show();
        }
        Intent chooser = Intent.createChooser(base, "Kirim laporan via");
        chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        act.startActivity(chooser);
    }
}
