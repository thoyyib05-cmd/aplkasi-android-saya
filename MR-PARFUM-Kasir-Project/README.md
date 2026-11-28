# Kasir MR. PARFUM — Aplikasi Android

Aplikasi kasir sederhana untuk toko parfum **MR. PARFUM** (Zona Bebas Bau Badan).
Developed by **Eko Juli Rahmawanto**.

## Fitur
- Input transaksi: **nama parfum** + **nominal** (ukuran 20/30/50/100 ml atau ukuran lain boleh dikosongkan)
- Saran nama parfum otomatis dari transaksi sebelumnya
- Penjualan **harian**, **mingguan** (Senin–Minggu), dan **bulanan berjalan** + proyeksi akhir bulan
- Grafik penjualan, parfum terlaris, hapus transaksi
- Kirim laporan **PDF via WhatsApp** (atau aplikasi lain): logo, tagline, alamat, tanggal & jam cetak,
  ringkasan, rekap per hari, parfum terlaris, rekap per ukuran, rincian transaksi, kolom tanda tangan, nomor halaman
- Data tersimpan di HP (offline, tanpa internet)

## Cara mendapatkan file APK (tanpa install apa pun di komputer)
1. Buat akun di https://github.com (gratis), lalu klik **New repository** → beri nama `mr-parfum-kasir` → **Create**.
2. Klik **uploading an existing file**, lalu seret **seluruh isi folder ini** (termasuk folder `.github`) → **Commit changes**.
   > Jika folder `.github` tidak ikut terunggah, buat file baru bernama `.github/workflows/build-apk.yml` lalu salin isinya.
3. Buka tab **Actions** → tunggu proses *Build APK MR. PARFUM* selesai (± 5 menit, tanda centang hijau).
4. Klik proses tersebut → bagian **Artifacts** → unduh **MR-PARFUM-Kasir-APK** (file .zip berisi `MR-PARFUM-Kasir.apk`).
5. Kirim APK ke HP, buka, izinkan *Install dari sumber tidak dikenal*, lalu pasang.

## Cara alternatif: Android Studio
Buka folder ini di Android Studio → tunggu sync → **Build › Build App Bundle(s) / APK(s) › Build APK(s)**.

## Catatan penting
- Data tersimpan di memori aplikasi. **Jangan "Hapus data/Clear data"** aplikasi atau uninstall, karena data transaksi ikut terhapus.
  Kirim laporan PDF secara rutin sebagai arsip.
- Untuk mengganti logo: timpa `app/src/main/assets/logo.png` (dan ikon di `app/src/main/res/mipmap-*`).
- Untuk mengubah alamat/tagline: edit bagian `STORE` di `app/src/main/assets/index.html`.
