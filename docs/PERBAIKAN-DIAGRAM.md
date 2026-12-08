# Perbaikan diagram dari dokumen kelompok JosJis

Gambar hasil perbaikan ada di `docs/diagrams/`: `erd-perbaikan.png`, `class-diagram-perbaikan.png`, `usecase-perbaikan.png`.

## ERD
1. `LOG_STOK_GUDANG`: `id_item` dan `id_staff` ditandai PK, padahal FK (PK hanya `id_log`).
2. `KANDANG.umur` dihapus; umur milik `HEWAN`.
3. `HEWAN.id_kandang` bertipe VARCHAR, seharusnya sama dengan PK kandang; `HEWAN.umur` bertipe VARCHAR di satu tempat, diseragamkan INT.
4. `ITEM_GUDANG` digambar dua kali, digabung menjadi satu tabel.
5. `STAFF.password` disimpan sebagai teks; diganti `password_hash` (BCrypt).
6. `TRANSAKSI_TIKET`: ditambah `harga_satuan` (salinan tarif saat transaksi) agar laporan lama tidak berubah saat tarif diganti.
7. Domain nilai dibatasi dengan CHECK (`role`, `jenis_item`, `tipe_mutasi`, `shift`, status), kapasitas > 0, stok >= 0.

## Class diagram
1. `Hewan.umur` bertipe String menjadi int.
2. Multiplicity `Kandang 1 : 1..* Hewan` menjadi `0..*` (kandang kosong sah).
3. `Staff` abstract; atribut `password` menjadi `passwordHash`; ditambah `getRole()` dan `getHakAkses()` (polymorphism).
4. `TransaksiTiket` ditambah `hargaSatuan`; `JenisTiket.hitungHarga()` diberi overload per jumlah.
5. Atribut bertipe teks bebas diganti enum: `JenisItem`, `TipeMutasi`, `Shift`, `StatusPakan`, `StatusTiket`.
6. Relasi `Staff` ke kelas transaksi digambar lewat subclass yang berwenang (Zookeeper memberi pakan, Dokter mencatat rekam medis, Staff Gudang mencatat mutasi, Admin mencatat tiket).

## Use case diagram
1. `<<extend>>` terbalik: panah extend harus dari use case ekstensi (pemakaian obat) ke use case dasar (rekam medis), bukan sebaliknya.
2. `<<include>>` "Mencatat Tiket" ke "Melihat Laporan" tidak tepat (mencatat tiket tidak selalu membuka laporan); laporan dibuat use case sendiri milik Admin.
3. Ditambah use case Login dan "Memberi Pakan" terpisah dari penjadwalan, agar `<<include>>` ke stok bermakna.
