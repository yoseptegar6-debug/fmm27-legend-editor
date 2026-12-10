# ⚽ FMM27 Legend Editor

![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B-10B981?style=flat-square&logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Java%20(Native%20SDK)-F59E0B?style=flat-square)
![APK Size](https://img.shields.io/badge/APK%20Size-~33%20KB-0EA5E9?style=flat-square)
![Legends](https://img.shields.io/badge/Legends-60%20Golden%20Era%20(2006--2021)-8B5CF6?style=flat-square)

**FMM27 Legend Editor** adalah aplikasi Android native ringan (~33 KB) untuk menyuntikkan **60 Pemain Legend Era Keemasan 2006–2021** (kondisi *Prime*, umur muda 18–21 tahun, status **Free Agent**) langsung ke dalam file save **Football Manager 27 Mobile (`.fms`)** tanpa root dan tanpa merusak struktur file save.

🌐 **Live Portfolio & Katalog Interaktif:** [https://yoseptegar6-debug.github.io/fmm27-legend-editor/](https://yoseptegar6-debug.github.io/fmm27-legend-editor/)  
📦 **Download APK (v1.0.0):** [GitHub Releases](https://github.com/yoseptegar6-debug/fmm27-legend-editor/releases/latest)  
📄 **Studi Kasus Portofolio:** [PORTOFOLIO_FMM27_LEGEND_EDITOR.md](PORTOFOLIO_FMM27_LEGEND_EDITOR.md)

---

## ✨ Fitur Utama

- **60 Legend Era Keemasan 2006–2021 Siap Pakai** — Neymar, Lionel Messi, Cristiano Ronaldo, Ronaldinho, Kaká, Thierry Henry, Zlatan Ibrahimović, Didier Drogba, Arjen Robben, Franck Ribéry, Xavi, Andrés Iniesta, Andrea Pirlo, Steven Gerrard, Frank Lampard, Luka Modrić, Toni Kroos, Paolo Maldini, Alessandro Nesta, Sergio Ramos, Carles Puyol, Gianluigi Buffon, Iker Casillas, Manuel Neuer, dan lainnya.
- **Zero-Shift In-Place Binary Patching** — Ukuran file save `.fms` (~77 MB) **tidak berubah 1 byte pun**, sehingga bebas dari *Load Failed* atau korupsi offset.
- **Dynamic Table Locator** — Secara otomatis menemukan *String Pool*, *Person Table*, *Player Table* (43.000+ pemain), dan *Name Index Tables* pada save FM 27 Mobile mana pun tanpa bergantung pada offset statis.
- **Preset Umur Muda & Custom Legend** — Pilih umur legend (`18–19 thn`, `19–20 thn`, atau `20–21 thn`), filter berdasarkan posisi (`FW / MF / DF / GK`), serta tambah pemain legend custom langsung dari HP.
- **Android Storage Access Framework (SAF)** — Buka dan export file `.fms` langsung di Android 8–16 tanpa perlu akses root.

---

## 🔬 Arsitektur Teknis Reverse-Engineering `.fms`

File save FM 27 Mobile (`.fms`) adalah stream biner uncompressed (~77 MB) dengan susunan utama:

| Komponen | Lokasi / Struktur | Fungsi di Patcher |
| :--- | :--- | :--- |
| **Header Preview** | Offset `0x00` | Nama klub manajer, tanggal in-game, versi build |
| **Table 0 (String Pool)** | Offset `810` (`int32 count` + length-prefixed UTF-8) | Seluruh pool nama pemain (~70.976 entri) |
| **Person Table** | Tepat setelah Table 0 (`FF*8 + count`) | Menyimpan `FirstName`, `Surname`, `CommonName`, `DOB`, `NationID`, `ClubID`, `Personality`, dan `PlayerIdx` |
| **Player Table** | Setelah Person Table (`FF*8 + count`, 82/101-byte struct) | Menyimpan 34 byte atribut prime, 15 rating posisi, kaki dominan, `CA/PA`, reputasi, tinggi & berat badan |
| **Name Index Tables** | 3 tabel 16-byte berurutan (`Surname`, `FirstName`, `CommonName`) | Pemetaan indeks nama ke Table 0 |

### Strategi *Zero-Shift Name Patching*
1. Aplikasi memindai seluruh pemain aktif yang berstatus **Free Agent** (`ClubID == -1`) dengan rating rendah (`CA <= 110`).
2. Jika nama Legend sudah tersedia di tabel `FirstName`/`Surname`/`CommonName`, indeks langsung dipasang.
3. Jika nama Legend belum ada di database FM 27 (misal *Ronaldinho*, *Kaká*, *Andrea Pirlo*), patcher memilih entri `CommonName` yang **tidak digunakan pemain aktif mana pun** dengan **panjang byte UTF-8 yang sama persis**, lalu menimpa string-nya *in-place* — **0 byte bergeser**.

---

## 📱 Cara Penggunaan di Android

1. Install `FMM27-Legend-Editor.apk` dari halaman [Releases](https://github.com/yoseptegar6-debug/fmm27-legend-editor/releases/latest).
2. Buka aplikasi → tekan **1. Buka Save (.fms)** dan pilih file save FM 27 Mobile (mis. `fmm_save_1.fms`).
3. Pilih preset umur muda & centang legend yang diinginkan.
4. Tekan **2. Suntikkan & Export Save (.fms)** dan simpan hasilnya.
5. Pindahkan file hasil export ke `Android/data/com.netflix.NGP.FootballManagerMobile/files/` (bisa rename ke `fmm_save_2.fms` agar save Slot 1 tetap aman).
6. Tutup aplikasi FM 27 Mobile dari *Recent Apps*, buka kembali, lalu **Load Game**!

---

## 🛠️ Struktur Project

```text
fmm27_legend_editor/
├── AndroidManifest.xml
├── src/com/yosep/fmm27legendeditor/
│   ├── MainActivity.java       # UI Native Android Dark Mode & Android SAF I/O
│   ├── FmsPatcher.java         # Dynamic .fms Binary Parser & Zero-Shift Patcher
│   └── LegendCatalog.java      # 60 Golden Era Legends + Authentic FM27 Prime Templates
├── docs/
│   └── index.html              # Interactive Portfolio & Legends Showcase (GitHub Pages)
├── PORTOFOLIO_FMM27_LEGEND_EDITOR.md
└── README.md
```

---

## 👤 Author

**Yosep Tegar Ireoko**  
GitHub: [@yoseptegar6-debug](https://github.com/yoseptegar6-debug)
