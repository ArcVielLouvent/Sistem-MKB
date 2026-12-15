# Ringkasan REST API

Semua endpoint kecuali `POST /api/auth/login` dan `GET /api/ping` butuh header `Authorization: Bearer <token>`.
Peran **mewarisi**: Koordinator Zookeeper lolos syarat ZOOKEEPER, Kepala Gudang lolos syarat STAF_GUDANG. Dokumentasi interaktif: `/swagger-ui.html`.
Kode galat: 400 input tidak valid, 401 token/akun tidak sah, 403 peran tidak berhak, 404 tidak ada, 409 aturan bisnis dilanggar (data tidak berubah).

| Area | Endpoint | Peran |
|---|---|---|
| Auth | `POST /api/auth/login`, `GET /api/auth/me`, `POST /api/auth/logout` | publik / login |
| Staf | `GET/POST/PUT /api/staff`, `PUT /api/staff/{id}/aktif`, `PUT /api/staff/{id}/spesialisasi` | Admin (GET list juga Koordinator) |
| Spesies | `GET /api/spesies` (semua); `POST/PUT/DELETE` | Admin |
| Kandang | `GET /api/kandang`; `POST/PUT/DELETE` (Koordinator); `POST /api/kandang/{id}/kebersihan` (Zookeeper) | login / Koordinator / Zookeeper |
| Hewan | `GET`; `POST`, `PUT`, `DELETE` (Zookeeper); `POST /{id}/pindah` (Zookeeper, Dokter ke karantina); `PUT /{id}/status` (Dokter); `POST/GET /{id}/kondisi`; `GET /{id}/riwayat-pindah` | sesuai |
| Penugasan area | `GET/POST/DELETE /api/penugasan-area`, `GET /saya` | Koordinator (GET juga Admin), Zookeeper |
| Jadwal jaga | `GET /api/jadwal-jaga/saya`; `GET/POST/DELETE /api/jadwal-jaga` (Koordinator untuk zookeeper, Admin untuk dokter) | Zookeeper, Dokter / Koordinator, Admin |
| Tukar shift | `POST /api/tukar-shift`, `GET /saya` (Zookeeper); `GET`, `PUT /{id}/setuju`, `PUT /{id}/tolak` (Koordinator) | |
| Pakan | `GET/POST/PUT/DELETE /api/template-makan`; `POST /api/tugas-makan/generate`; `GET /api/tugas-makan?tanggal`; `POST /api/tugas-makan/{id}/beri`; `GET /api/laporan-harian` | Koordinator / Zookeeper |
| Kesehatan | `GET/POST /api/jadwal-periksa`, `PUT /{id}/batal`; `GET/POST /api/rekam-medis` | Dokter (GET juga Zookeeper, Admin) |
| Gudang | `GET /api/item-gudang`, `/menipis` (login); `POST/PUT/DELETE` (Staf Gudang); `GET /api/log-stok` (Kepala Gudang, Admin) | |
| Permintaan | `POST /api/permintaan/pakan` (Zookeeper), `/obat` (Dokter); `PUT /{id}/setuju`, `/tolak` (Koordinator untuk pakan, Kepala untuk obat); `POST /{id}/serahkan`, `/terima-kembali` (Staf Gudang); `POST /{id}/terima`, `/kembalikan`, `/selesai` (pemohon) | |
| Pengadaan | `POST /api/pengadaan` (Staf Gudang); `PUT /{id}/setuju`, `/tolak` (Kepala); `POST /{id}/terima` (Staf Gudang) | |
| Stok opname | `POST /api/stok-opname` (Staf Gudang); `POST /{id}/periksa` (Kepala, alasan wajib tiap selisih) | |
| Tiket | `GET/POST/PUT /api/jenis-tiket`; `POST/GET /api/transaksi-tiket`; `POST /{id}/batal`; `GET /api/laporan`; `GET /api/audit-log` | Admin |

## Aturan bisnis yang dijaga backend (system flow)
- Login: akun aktif dan password cocok hash, pesan galat generik. Tiap request: token valid, akun masih aktif, peran boleh, input valid, lalu aturan bisnis dalam satu transaksi (gagal = rollback), commit data bersama audit log.
- Tiket: kode QR unik (duplikat 409), tarif disalin ke transaksi (laporan lama tidak berubah saat tarif diganti).
- Hewan: spesies hewan harus sama dengan peruntukan kandang, kapasitas tidak boleh penuh; Dokter hanya memindahkan ke kandang karantina.
- Rekam medis: spesies hewan harus dalam spesialisasi dokter; status menular menghasilkan `sarankanKarantina`.
- Permintaan: pakan disetujui Koordinator, obat disetujui Kepala Gudang; tidak boleh menyetujui permintaan sendiri; penyerahan mengurangi stok dan mencatat mutasi KELUAR (stok kurang = 409); pengembalian sisa menambah stok (MASUK).
- Pengadaan: disetujui Kepala Gudang (bukan pengaju); penerimaan menambah stok. Opname: koreksi wajib beralasan, tercatat sebagai mutasi KOREKSI.
- Tugas makan dibuat dari template per hewan aktif tiap 00:00 (atau manual), hanya bisa diisi zookeeper yang ditugaskan pada spesies/kandang itu.
- Stok menipis (<= ambang minimum) tampil di `/api/item-gudang/menipis` dan dicek tiap jam.
