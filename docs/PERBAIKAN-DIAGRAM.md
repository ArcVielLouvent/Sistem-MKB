# Catatan implementasi terhadap diagram terbaru (v2)

Sumber: `docs/diagrams/v2/` (class diagram, ERD + flow + system flow, use case). Diagram v2 dipakai apa adanya; berikut hal yang
tidak eksplisit atau tidak konsisten antar diagram dan keputusan yang diambil di kode.

| # | Temuan | Keputusan |
|---|---|---|
| 1 | Class `ItemObat.kadaluarsa` ada, tetapi ERD `ITEM_GUDANG` tidak punya kolomnya | Ditambah kolom `kadaluarsa DATE` (null untuk pakan); obat kedaluwarsa ditolak saat dipakai |
| 2 | `LOG_STOK.jumlah` untuk tipe KOREKSI bisa naik atau turun | Disimpan sebagai selisih bertanda; MASUK/KELUAR selalu positif (CHECK) |
| 3 | Alur pengembalian sisa punya dua langkah (pemohon mengembalikan, gudang menerima), status ERD berupa string | Ditambah status `DIKEMBALIKAN` di antara DITERIMA dan SELESAI |
| 4 | `TUKAR_SHIFT` tidak punya kolom pengganti | Persetujuan berarti pengaju dibebaskan dari shift itu (`dibebaskan=true` di jadwal); penyusunan ulang pengganti dilakukan Koordinator lewat jadwal baru |
| 5 | `PENUGASAN_AREA` punya `id_spesies` dan `id_kandang` | Keduanya nullable, minimal satu terisi (CHECK) |
| 6 | Class: `Permintaan.penyetuju(): Staff` abstract | Diimplementasi `penyetuju(): RoleStaff` (peran yang berwenang) agar tidak bergantung pada proxy Hibernate |
| 7 | Use case: Dokter "Pindah ke kandang karantina" tidak ada di class diagram | Dokter boleh memindahkan hanya ke kandang bertipe KARANTINA, untuk spesies dalam spesialisasinya |
| 8 | Use case: Kepala Gudang digambar terhubung ke Staf Gudang | Diimplementasi sebagai pewarisan (`KepalaGudang extends StafGudang`), sama halnya Koordinator ke Zookeeper |
| 9 | Pemberian pakan tidak memotong stok gudang | Stok keluar hanya lewat permintaan yang diserahkan; tugas makan hanya mencatat pemberian dan sisa |
| 10 | Pemakaian obat tidak memotong stok | Sama: obat didapat lewat permintaan obat yang sudah diserahkan |
| 11 | `AUDIT_LOG.id_staff` NOT NULL tidak cocok dengan job sistem | Dibuat nullable (null = dijalankan sistem, mis. pembuatan tugas makan 00:00) |
| 12 | Kolom `created_at`/`updated_at` dari BaseEntity tidak digambar di ERD | Ada di semua tabel kecuali tabel penghubung `dokter_spesies` |
