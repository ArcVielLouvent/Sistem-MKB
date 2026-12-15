# Database (Neon / Postgres) dan cara menjalankan tanpa berbagi secret

Backend memakai **Postgres**. Skema 27 tabel ada di `backend/src/main/resources/db/schema.sql` dan mengikuti ERD terbaru
(`docs/diagrams/v2/erd-flow-systemflow.pdf`). File yang sama dipakai Neon, H2 (laptop dan tes CI), dan Postgres Docker.

## Tiga cara menjalankan (pilih yang paling ringan)

| Cara | Perlu secret? | Data | Untuk apa |
|---|---|---|---|
| **1. Profil `dev` (bawaan)**: `cd backend && mvn spring-boot:run` | **Tidak** | H2 in-memory, hilang saat berhenti; akun dan data contoh dimuat otomatis | Pengembangan sehari-hari, tiap anggota di laptop sendiri |
| **2. Neon via OAuth**: `scripts/dev-neon.sh` atau `scripts/dev-neon.ps1` | **Tidak ada yang disalin**: login Neon lewat browser, kredensial diambil `neonctl` saat dijalankan dan hanya hidup di proses itu | Database Neon bersama | Tes integrasi ke database tim |
| **3. Docker**: `docker compose up --build` | Tidak (kredensial lokal sekali pakai) | Postgres lokal | Mencoba seluruh stack |

### Cara 1: profil dev
Tidak ada konfigurasi. Login contoh (password semuanya `password123`): `admin`, `koordinator`, `zookeeper`, `dokter`, `gudang`, `kepala`.
Kunci token dibuat acak per proses (`AUTH_SECRET` boleh kosong), jadi tidak ada rahasia di mana pun.

### Cara 2: Neon tanpa memindahkan secret
Postgres selalu butuh kredensial di level protokol, jadi yang dihilangkan adalah **penyimpanan dan pemindahan** secret:
tiap anggota login ke akun Neon-nya sendiri, lalu `neonctl connection-string` mengambil kredensial saat itu juga dan
skrip memasangnya sebagai environment variable untuk satu proses `mvn spring-boot:run`. Tidak ada file `.env`, tidak ada
password di chat atau repo.

Sekali saja:
1. Pemilik project mengundang email tiap anggota di Neon: **Settings > Members** pada organisasi/project (project id `fancy-haze-36499301`).
2. Anggota memasang Node.js (untuk `npx`), JDK 21, dan Maven.

Setiap kali:
```bash
./scripts/dev-neon.sh            # Linux/macOS/Git Bash
.\scripts\dev-neon.ps1           # Windows PowerShell
```
Pertama kali browser terbuka untuk login. Variabel opsional: `NEON_BRANCH` (pakai branch Neon pribadi agar data tidak bentrok),
`NEON_DATABASE`, `NEON_PROJECT_ID`.

Profil `postgres` dipilih otomatis oleh skrip. Profil ini tidak membuat atau mengubah tabel (`ddl-auto=validate`, `sql.init=never`).

### Staging/produksi
Satu-satunya tempat secret ada: environment host atau GitHub Actions secrets, diisi **sekali** oleh pemilik repo
(`DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `AUTH_SECRET`, opsional `ADMIN_USERNAME`/`ADMIN_PASSWORD`).
Tanpa `ADMIN_PASSWORD`, admin awal dibuat dengan password acak yang dicetak **sekali** di log.

## Skema
- Dijalankan **sekali** pada database Postgres baru (Neon SQL Editor, `psql -f schema.sql`, atau MCP). Memakai `CREATE TABLE IF NOT EXISTS`.
- Mengubah skema: edit `schema.sql` dan jalankan `ALTER` di database; jangan memakai `ddl-auto=update`.
- Migrasi dari skema lama (11 tabel) ke skema ini: `docs/migrasi-v1-ke-v2.sql` (tabel lama dipindah ke schema `arsip_v1`, tanpa DROP; sudah dijalankan di Neon tim).

### Kelompok tabel (27)
| Kelompok | Tabel |
|---|---|
| Kandang & Hewan | spesies, kandang, kebersihan_kandang, hewan, riwayat_pindah, kondisi_hewan |
| Staf & Penjadwalan | staff, dokter_spesies, jadwal_jaga, tukar_shift, penugasan_area |
| Gudang & Stok | item_gudang, permintaan_stok, item_permintaan, pengadaan, item_pengadaan, stok_opname, detail_opname, log_stok |
| Pakan | template_makan, tugas_makan |
| Kesehatan | jadwal_periksa, rekam_medis, pemakaian_obat |
| Tiket & Audit | jenis_tiket, transaksi_tiket, audit_log |

## Variabel lingkungan
| Variabel | Fungsi |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `dev` (bawaan, H2), `postgres` (Neon/Supabase/Docker) |
| `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` | Koneksi profil `postgres` (diisi `dev-neon` otomatis) |
| `AUTH_SECRET` | Kunci token (min 16 karakter). Kosong = acak per proses (token hilang saat restart). Isi di staging/produksi |
| `AUTH_TTL_HOURS` | Masa berlaku token (default 12) |
| `ADMIN_USERNAME`, `ADMIN_PASSWORD` | Admin awal bila tabel `staff` kosong (profil non-dev) |
| `CORS_ALLOWED_ORIGINS` | Origin frontend |
