# Ringkasan REST API (backend)

Semua endpoint di bawah `/api`. Kecuali `/api/ping` dan `POST /api/auth/login`, wajib header
`Authorization: Bearer <token>` (token dari login). Dokumentasi interaktif: `/swagger-ui.html`.
Kesalahan: 400 validasi, 401 belum login, 403 peran salah, 404 tidak ditemukan, 409 aturan bisnis/data bentrok.

| Modul | Endpoint | Peran |
|---|---|---|
| Auth | `POST /auth/login`, `GET /auth/me`, `POST /auth/logout` | semua |
| Staff | `GET/POST/PUT/DELETE /staff` | Admin |
| Kandang | `GET /kandang`, `POST`, `PUT /{id}`, `PUT /{id}/kebersihan`, `DELETE` | Admin, Zookeeper (baca: + Dokter; hapus: Admin) |
| Hewan | `GET/POST/PUT /hewan`, `PUT /{id}/status`, `PUT /{id}/kandang`, `DELETE` | Admin, Zookeeper (status: + Dokter) |
| Jadwal staff | `GET/POST/PUT/DELETE /jadwal-staff` | Admin (baca: + Zookeeper) |
| Gudang | `GET/POST/PUT/DELETE /item-gudang`, `POST /{id}/stok-masuk`, `POST /{id}/stok-keluar`, `GET /{id}/log` | Staff Gudang (baca: semua staff) |
| Pakan | `GET/POST /pemberian-pakan`, `POST /{id}/selesai` (potong stok), `POST /{id}/batal` | Admin, Zookeeper (selesai: Zookeeper) |
| Rekam medis | `GET /rekam-medis`, `POST` (obat memotong stok) | Dokter Hewan (baca: + Admin, Zookeeper) |
| Tiket | `/jenis-tiket` CRUD, `POST /transaksi-tiket`, `GET`, `POST /{id}/batal` | Admin |
| Laporan | `GET /laporan?dari&sampai&batasStok` | Admin |

Aturan bisnis utama: kandang tidak boleh melebihi kapasitas; stok tidak boleh minus; pemberian pakan dan
pemakaian obat memotong stok dan mencatat log (semua dalam satu transaksi, rollback bila gagal); kode QR tiket unik;
jadwal jaga hanya untuk Zookeeper dan tidak boleh ganda pada tanggal+shift yang sama.
