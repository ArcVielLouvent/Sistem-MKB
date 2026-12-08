# Database: Neon atau Supabase

Backend hanya butuh **Postgres**; keduanya bisa dipakai. Rekomendasi: **Neon** (Postgres murni, setup paling singkat).
Satu database dipakai bersama satu kelompok; untuk eksperimen pribadi gunakan branch Neon atau Postgres lokal.

Backend membaca tiga variabel lingkungan: `DATABASE_URL` (format JDBC), `DATABASE_USERNAME`, `DATABASE_PASSWORD`.

## Neon
1. Buat project di <https://neon.tech>, lalu buka **Connect** pada dashboard.
2. Connection string berbentuk `postgresql://USER:PASSWORD@HOST/DBNAME?sslmode=require`. JDBC tidak memakai
   user/password di dalam URL, jadi pecah menjadi:
   ```
   DATABASE_URL=jdbc:postgresql://HOST/DBNAME?sslmode=require
   DATABASE_USERNAME=USER
   DATABASE_PASSWORD=PASSWORD
   ```
3. Jika string dari Neon memuat `channel_binding=require`, hapus parameter itu dari `DATABASE_URL`.
4. Host berakhiran `-pooler` memakai connection pooling; boleh dipakai untuk backend.

## Supabase
1. Buat project di <https://supabase.com>, buka **Connect** dan salin parameter koneksi Postgres.
2. Gunakan **Session pooler** (port 5432) jika jaringanmu tidak mendukung IPv6:
   ```
   DATABASE_URL=jdbc:postgresql://<host-pooler>:5432/postgres?sslmode=require
   DATABASE_USERNAME=postgres.<project-ref>
   DATABASE_PASSWORD=<password database>
   ```
3. *Transaction pooler* (port 6543) hanya jika perlu; tambahkan `prepareThreshold=0` pada URL.
4. Format pasti (host/user) bisa berbeda per project, ikuti yang tertera di dashboard.

## Skema
- Skema ada di `backend/src/main/resources/db/schema.sql` (11 tabel, sesuai `docs/diagrams/erd-perbaikan.png`).
  Jalankan **sekali** pada database baru (Neon SQL Editor, `psql -f`, atau MCP/CLI). File yang sama dipakai tes H2 di CI.
- Default `JPA_DDL_AUTO=validate`: Hibernate hanya memastikan entity cocok dengan skema, tidak mengubah tabel.
  Ubah skema dengan mengedit `schema.sql` (dan menjalankan `ALTER` di database), jangan lewat `update`.
- Tes otomatis memakai H2 (mode PostgreSQL) sehingga tidak menyentuh database cloud.

## Variabel lingkungan backend
| Variabel | Fungsi |
|---|---|
| `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` | Koneksi Neon/Postgres |
| `AUTH_SECRET` | **Wajib**, minimal 16 karakter; kunci tanda tangan token login |
| `AUTH_TTL_HOURS` | Masa berlaku token (default 12) |
| `ADMIN_USERNAME`, `ADMIN_PASSWORD` | Akun Admin pertama, dibuat otomatis hanya bila tabel `staff` kosong |
