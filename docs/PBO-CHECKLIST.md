# Checklist konsep PBO

Centang saat konsep sudah diterapkan **dan ada tesnya**. Isi kolom "Lokasi" dengan file/class yang menerapkannya
(berguna saat presentasi). Kolom "Ide" hanya usulan; kelompok bebas menentukan desainnya.

| ✔ | Konsep | Ide penerapan di kebun binatang | Lokasi |
|---|---|---|---|
| [ ] | Class & object | Entity: hewan, kandang, staf, pengunjung, tiket, stok | |
| [ ] | Atribut, constructor, `this` | Constructor yang memvalidasi input | |
| [ ] | Access modifier | Field `private`, method internal `protected`/package-private | |
| [ ] | `static` & `final` | Konstanta (kapasitas maks., harga), utility class `final` | |
| [ ] | Encapsulation | Setter yang memvalidasi; stok hanya berubah lewat method | |
| [ ] | Inheritance | `Animal` → `Mammal`/`Bird`/`Reptile`; `Staff` → `Keeper`/`Veterinarian` | |
| [ ] | Abstract class | `Animal`, `Person`, `Ticket` | |
| [ ] | Interface | `Feedable`, `Treatable` (+ default method) | |
| [ ] | Polymorphism (overriding) | `makeSound()`, `dailyFoodKg()`, `unitPrice()` | |
| [ ] | Overloading | Dua versi method pencarian/tambah dengan parameter berbeda | |
| [ ] | Association | Hewan → kandang, tiket → pengunjung | |
| [ ] | Aggregation | Kandang punya hewan, hewan tetap ada tanpa kandang | |
| [ ] | Composition | `FeedingSession` memiliki `FeedingItem` (dibuat di dalam pemiliknya) | |
| [ ] | Custom exception | Turunan `ZooException`: kandang penuh, stok kurang | |
| [ ] | `throw` / `throws` | Method aturan bisnis menyatakan `throws` | |
| [ ] | `try/catch/finally` | Penanganan di service/handler | |
| [ ] | Checked vs unchecked | `ZooException` (checked) vs `ResourceNotFoundException` (unchecked) | |
| [ ] | Generics | `AbstractCrudService<T, R>` | |
| [ ] | Collections | `List`/`Map`/`Set` pada relasi dan laporan | |
| [ ] | Design pattern | Facade (dashboard), Factory (membuat hewan sesuai kategori) | |
| [ ] | Relasi database | Foreign key sesuai ERD (`docs/ARCHITECTURE.md`) | |

## Pembagian modul

| Modul | Penanggung jawab | Status |
|---|---|---|
| Hewan | | |
| Kandang | | |
| Pakan | | |
| Kesehatan | | |
| Gudang | | |
| Staf | | |
| Pengunjung & Tiket | | |

## Pemetaan v2 (class diagram terbaru)
| Konsep | Lokasi di kode |
|---|---|
| Enkapsulasi | `Staff.passwordHash` private + `login()`; `ItemGudang.jumlahStok` hanya berubah lewat `tambahStok/kurangiStok/koreksiStok`; konstruktor `Staff` protected |
| Abstraksi | `Staff`, `ItemGudang`, `Permintaan`, `RekamMedis` (abstract class + abstract method `getRole`, `validasiPemakaian`, `jenisBarang`, `penyetuju`, `ringkasan`) |
| Pewarisan | `Zookeeper -> KoordinatorZookeeper`, `StafGudang -> KepalaGudang`, `Staff -> Admin/DokterHewan`, `ItemGudang -> ItemPakan/ItemObat`, `Permintaan -> PermintaanPakan/PermintaanObat`, `RekamMedis -> Pemeriksaan/Vaksinasi` |
| Polimorfisme | override `getHakAkses()`, `validasiPemakaian()`, `penyetuju()`, `ringkasan()`; `Staff.buat(role, ...)` dan `ItemGudang.buat(jenis, ...)` memilih subclass |
| Overloading | `ItemGudang.tambahStok(n)` / `tambahStok(n, alasan)`, `Permintaan.tolak(oleh)` / `tolak(oleh, alasan)`, `JenisTiket.hitungHarga()` / `hitungHarga(jumlah)` |
| Interface | `Terjadwal` (JadwalJaga, JadwalPeriksa, TugasMakan), `Disetujui` (Permintaan, Pengadaan, TukarShift), `Diaudit` (LogStok, TransaksiTiket, Permintaan, Pengadaan) |
| Komposisi/agregasi | Kandang-KebersihanKandang, Hewan-KondisiHewan/RiwayatPindah, Permintaan-ItemPermintaan, Pengadaan-ItemPengadaan, StokOpname-DetailOpname, JadwalJaga-TukarShift, RekamMedis-PemakaianObat |
| Exception | `ZooException` (checked) dengan `EnclosureFull`, `SpeciesMismatch`, `InsufficientStock`, `OutsideSpecialization`, `ScheduleConflict`, `Approval`, `TicketAlreadyUsed`, dst.; dipetakan ke 409 oleh `GlobalExceptionHandler` |
| Tes aturan PBO | `backend/src/test/java/com/josjis/mkb/domain/DomainLogicTest.java` |
