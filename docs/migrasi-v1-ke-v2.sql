-- Migrasi Neon dari skema lama (11 tabel) ke skema v2 (27 tabel). SUDAH dijalankan di project fancy-haze-36499301 pada 2026-12-15.
-- Tidak ada DROP: tabel lama dipindah ke schema "arsip_v1" (data aman, bisa dikembalikan). Branch cadangan: cadangan-skema-v1-2026-12-15.
-- Sesudah ini jalankan backend/src/main/resources/db/schema.sql (CREATE TABLE IF NOT EXISTS).
CREATE SCHEMA IF NOT EXISTS arsip_v1;
ALTER TABLE hewan SET SCHEMA arsip_v1;
ALTER TABLE item_gudang SET SCHEMA arsip_v1;
ALTER TABLE jadwal_staff SET SCHEMA arsip_v1;
ALTER TABLE jenis_tiket SET SCHEMA arsip_v1;
ALTER TABLE kandang SET SCHEMA arsip_v1;
ALTER TABLE log_stok_gudang SET SCHEMA arsip_v1;
ALTER TABLE pemberian_pakan SET SCHEMA arsip_v1;
ALTER TABLE penggunaan_obat SET SCHEMA arsip_v1;
ALTER TABLE rekam_medis SET SCHEMA arsip_v1;
ALTER TABLE staff SET SCHEMA arsip_v1;
ALTER TABLE transaksi_tiket SET SCHEMA arsip_v1;
-- Bila arsip sudah tidak diperlukan: DROP SCHEMA arsip_v1 CASCADE;
