# DESIGN.md — Sistem-MKB (Botanical Field Ledger)

**Design Read:** Operational zoo management workspace for zoo staff (Admin, Koordinator, Zookeeper, Dokter Hewan, Staf Gudang, Kepala Gudang), in a **Botanical Field Ledger** visual language.
**Dial:** `ENERGY 1 / RHYTHM 2 / MOTION 1`

## 1. Visual Identity & Purpose

Sistem-MKB adalah aplikasi kerja harian pengelola kebun binatang, bukan landing page pemasaran. Arah desain **Botanical Field Ledger** memadukan ketegasan buku catatan lapangan (ledger) dengan palet botani yang sudah dirintis di repositori:

- **Core Colors (3 core + 1 accent, R-29):**
  - `--canopy: #173b34` (Deep Canopy — sidebar navigasi & identitas utama, kontras tinggi dengan teks `#e9f1ed`, rasio > 11:1)
  - `--moss: #3d6b44` (Moss Green — aksi primer & indikator sehat/selesai, kontras putih `#ffffff` > 5.8:1)
  - `--mist: #f2f5f3` & `--paper: #ffffff` (Field Mist & Ledger Paper — permukaan kerja bersih dan tenang)
  - **Accent:** `--savanna: #c48820` / `--savanna-bright: #e0a838` (Savanna Ochre — indikator fokus keyboard, penanda menu aktif, dan aksen tunggal pada momen prioritas)
- **Semantic Status Colors (selalu berpasangan dengan teks & ikon, R-25 & C-4):**
  - `--ok-bg: #e1efe3`, `--ok-ink: #1e4624` (Sehat, Bersih, Selesai, Disetujui)
  - `--warn-bg: #fbefd2`, `--warn-ink: #6e4808` (Pemulihan, Diajukan, Stok Menipis)
  - `--danger-bg: #f8e4de`, `--danger-ink: #8f2d1b` (Sakit, Menular, Kotor, Ditolak, Dibatalkan)
  - `--info-bg: #dfeaf3`, `--info-ink: #1e4260` (Karantina, Diserahkan, Diperiksa)
- **Neutral Ink & Borders:**
  - `--ink: #182623` (teks utama di atas `#ffffff` > 14:1)
  - `--ink-soft: #4a5a54` (teks sekunder di atas `#ffffff` > 6.5:1 dan di atas `#f2f5f3` > 5.9:1, lolos WCAG AA 4.5:1)
  - `--line: #cbd6d0` (garis pemisah 1px yang tegas tanpa bayangan berlebih)

## 2. Typography (R-06)

- **Display / Headings (`Fraunces`):** Serif editorial yang memberi karakter catatan lapangan konservasi dan membedakan judul halaman (`h1`) dari data tabel.
- **UI & Data (`Source Sans 3`):** Sans-serif humanis dengan keterbacaan tinggi pada formulir, tabel operasional, dan label tombol.
- **Codes & Tabular Numbers (`JetBrains Mono`):** Khusus untuk kode kandang (`KDG-01`), kode QR tiket, ID entitas, jam makan, dan kolom angka (`font-variant-numeric: tabular-nums`) agar kolom angka rata dan mudah dipindai.

## 3. Layout, Rhythm & Anti-Slop Rules

- **Struktur Shell:** Sidebar tetap di desktop (`248px`) dengan pengelompokan domain (Utama, Satwa & Habitat, Operasional, Gudang & Logistik, SDM & Jadwal, Administrasi). Di tablet/mobile (`<= 900px`), navigasi beralih ke topbar kompak dengan tombol menu berlabel `"Menu"` yang membuka drawer aksesibel (`Escape` untuk menutup, fokus kembali ke tombol pemicu).
- **Tanpa Nested Boxes (R-12, R-14, R-31):** Satu lapisan panel per kelompok konten. Hierarki dibentuk lewat tipografi, garis batas tipis (`--line`), dan whitespace struktural, bukan card di dalam card atau bayangan melayang.
- **Rhythm (Dial 2):** Beranda menampilkan status koneksi + ringkasan nyata sesuai peran + pintasan tindakan cepat. Halaman modul memvariasikan layout antara bar filter + tabel utama, tab terstruktur, dan panel ringkasan.
- **Motion (Dial 1):** Hanya transisi hover/focus singkat (`120ms ease`) dan buka-tutup modal/drawer; dinonaktifkan otomatis di bawah `prefers-reduced-motion: reduce`.
- **Aksesibilitas & Target Sentuh (R-03, R-32, R-39):** Semua tombol, tautan nav, tab, dan input memiliki tinggi minimal `44px` di layar sentuh, `cursor: pointer` pada kontrol aktif, `cursor: not-allowed` pada kontrol nonaktif, dan `:focus-visible` `3px solid var(--savanna-bright)`.
- **Kejujuran Data & Copywriting (R-02, R-17, R-26, R-27):** Bahasa Indonesia lugas dan operasional tanpa karakter em dash (`—`). Tidak ada angka statistik fiktif. Setiap tampilan data wajib menyediakan state loading, empty, dan error.
