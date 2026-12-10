# 🏆 Portofolio Proyek: FMM27 Legend Editor (Android Native Binary Save Editor)

**Developer:** Yosep Tegar Ireoko  
**Kategori:** Mobile Engineering • Binary Reverse Engineering • Game Modding Tool  
**Tech Stack:** Java 11, Android SDK (API 26–35), `aapt2`, `d8`, `zipalign`, `apksigner`, Storage Access Framework (SAF)  
**Repository:** [github.com/yoseptegar6-debug/fmm27-legend-editor](https://github.com/yoseptegar6-debug/fmm27-legend-editor)  
**Live Showcase:** [yoseptegar6-debug.github.io/fmm27-legend-editor](https://yoseptegar6-debug.github.io/fmm27-legend-editor/)

---

## 1. Latar Belakang & Masalah

Di **Football Manager 27 Mobile**, banyak pemain legendaris era keemasan 2006–2021 (seperti *Ronaldinho, Kaká, Thierry Henry, Andrea Pirlo, Paolo Maldini, Gianluigi Buffon, Didier Drogba, Arjen Robben*) sudah pensiun dan tidak lagi tersedia sebagai pemain aktif, sementara legenda yang masih tersisa seperti *Neymar, Messi, dan Cristiano Ronaldo* sudah berusia lanjut.

Di sisi lain:
- File teks `changes.txt` pada FM Mobile modern **tidak mendukung** pembuatan pemain baru, pengubahan umur, maupun pengeditan atribut *prime*.
- Mengedit file database `.fmf` di dalam APK berisiko merusak *signature* aplikasi dan memicu *force close*.
- Pengguna membutuhkan solusi yang **aman, praktis, tanpa root**, dan bisa dijalankan langsung di HP Android.

---

## 2. Pendekatan & Solusi Teknis

### A. Reverse Engineering Format Save Biner `.fms`
Melalui analisis biner langsung pada file save FM 27 Mobile (~77 MB), ditemukan bahwa:
1. File `.fms` adalah stream biner **uncompressed** tanpa whole-file checksum.
2. Seluruh string nama tersimpan di **Table 0** (offset `810`) sebagai array UTF-8 length-prefixed (~70.976 string).
3. Data pemain tersebar secara terhubung antara **Person Table** (identitas, tanggal lahir, kewarganegaraan, `ClubID`, mentalitas, dan pointer `PlayerIdx`) serta **Player Table** (struct 82/101-byte berisi 34 byte atribut terenkode, 15 rating posisi, kaki dominan, `CA/PA`, reputasi, tinggi, dan berat badan).
4. Pemetaan nama menggunakan tiga tabel indeks 16-byte berurutan (`SurnameTable`, `FirstNameTable`, `CommonNameTable`).

### B. Arsitektur *Zero-Shift In-Place Patching*
Agar file save hasil modifikasi **100% stabil dan anti-corrupt**, dirancang mekanisme patching tanpa mengubah ukuran file:
- **Dynamic Table Locator:** Memindai struktur header (`FF*8 + count`) secara dinamis sehingga tetap akurat meski ukuran save berubah antar musim atau antar perangkat.
- **Low-CA Free Agent Slot Recycling:** Memanfaatkan slot pemain berstatus *Free Agent* (`ClubID == -1`) dengan `CA <= 110` sehingga tidak menyentuh data kontrak klub atau daftar skuad.
- **Zero-Shift Name Injection:** Untuk nama legenda yang belum ada di database FM 27, algoritma mencari entri `CommonName` yang tidak dipakai pemain aktif dengan **panjang byte UTF-8 identik**, lalu menimpanya *in-place* — **0 byte pergeseran**.
- **Authentic Prime Attribute Templates:** Atribut 34-byte tiap peran (`ST`, `Winger`, `CAM`, `CM`, `DM`, `CB`, `FB`, `GK`) diekstrak dari profil pemain top dunia asli di FM 27 agar simulasi match engine tetap realistis.

### C. Aplikasi Android Native Ultra-Ringan (~33 KB)
- Dibangun murni dengan Android SDK + Java tanpa dependensi library eksternal berat.
- Menggunakan **Storage Access Framework (`ACTION_OPEN_DOCUMENT` & `ACTION_CREATE_DOCUMENT`)** agar kompatibel dengan aturan *Scoped Storage* Android modern tanpa perlu root.
- Pemrosesan file 77 MB dijalankan di background thread (`ExecutorService`) dengan `android:largeHeap="true"` agar UI tetap responsif.

---

## 3. Hasil & Verifikasi

- ✅ **Pengujian End-to-End pada Save Asli (77.030.611 bytes):** 60 dari 60 Legend berhasil disuntikkan (`0 skipped`), ukuran file tetap identik hingga 1 byte terakhir, dan lolos *re-parse* tanpa error.
- ✅ **Pengujian Langsung di Game FM 27 Mobile (Android):** Save berhasil dimuat (*Load Game* sukses tanpa crash) dan seluruh 60 Legend muncul sebagai **Free Agent umur muda (18–20 thn) dengan statistik Prime**.
- ✅ **Build APK Signed (v2 + v3):** Ukuran akhir hanya **33 KB**, siap install di Android 8.0 ke atas.

---

## 4. Pelajaran & Nilai Tambah

Proyek ini menunjukkan kemampuan lengkap dalam:
- **Low-level Binary Analysis & Reverse Engineering** (memetakan struktur biner proprietary 77 MB tanpa dokumentasi resmi).
- **Safe Data Engineering** (merancang strategi *zero-shift in-place mutation* untuk menjamin integritas data).
- **Native Android Engineering** (membangun aplikasi Android modern, bersih, dan super-efisien dari nol dengan toolchain SDK murni).
