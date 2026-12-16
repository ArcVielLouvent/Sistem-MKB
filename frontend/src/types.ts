/**
 * Tipe data TypeScript yang disinkronkan dengan DTO & Enum backend (Spring Boot).
 */

export type RoleStaff =
  | 'ADMIN'
  | 'KOORDINATOR_ZOOKEEPER'
  | 'ZOOKEEPER'
  | 'DOKTER_HEWAN'
  | 'STAF_GUDANG'
  | 'KEPALA_GUDANG';

export type TipeKandang = 'REGULER' | 'KARANTINA';
export type KondisiKebersihan = 'BERSIH' | 'KOTOR';
export type StatusKesehatan = 'SEHAT' | 'SAKIT' | 'MENULAR' | 'PEMULIHAN';
export type Shift = 'PAGI' | 'SIANG' | 'MALAM';
export type StatusTukarShift = 'DIAJUKAN' | 'DISETUJUI' | 'DITOLAK';
export type StatusTugas = 'TERJADWAL' | 'SELESAI';
export type JenisPemeriksaan = 'PERIKSA' | 'VAKSIN';
export type StatusJadwalPeriksa = 'TERJADWAL' | 'SELESAI' | 'DIBATALKAN';
export type JenisItem = 'PAKAN' | 'OBAT';
export type TipeMutasi = 'MASUK' | 'KELUAR' | 'KOREKSI';
export type SumberMutasi = 'PENGADAAN' | 'PERMINTAAN' | 'PENGEMBALIAN' | 'OPNAME' | 'MANUAL';
export type StatusPermintaan =
  | 'DIAJUKAN'
  | 'DISETUJUI'
  | 'DITOLAK'
  | 'DISERAHKAN'
  | 'DITERIMA'
  | 'DIKEMBALIKAN'
  | 'SELESAI';
export type StatusPengadaan = 'DIAJUKAN' | 'DISETUJUI' | 'DITOLAK' | 'DITERIMA';
export type StatusOpname = 'DIHITUNG' | 'DIPERIKSA';
export type StatusTiket = 'TERPAKAI' | 'DIBATALKAN';

export interface PingResponse {
  status: string;
  service: string;
}

// Staff & Auth
export interface StaffResponse {
  id: number;
  nama: string;
  username: string;
  role: RoleStaff;
  aktif: boolean;
  hakAkses: string[];
  spesialisasi: number[];
}

export interface TokenResponse {
  token: string;
  user: StaffResponse;
}

export interface LoginReq {
  username: string;
  password: string;
}

export interface StaffCreateReq {
  nama: string;
  username: string;
  password: string;
  role: RoleStaff;
}

export interface StaffUpdateReq {
  nama: string;
  password?: string;
  role?: RoleStaff;
}

// Master: Spesies, Kandang, Hewan, Penugasan
export interface SpesiesRes {
  id: number;
  namaSpesies: string;
  kategori: string;
  jenisPakan: string;
}

export interface SpesiesReq {
  namaSpesies: string;
  kategori: string;
  jenisPakan: string;
}

export interface KandangRes {
  id: number;
  kode: string;
  zona: string;
  kapasitasMaks: number;
  sisaKapasitas: number;
  tipe: TipeKandang;
  statusKebersihan: KondisiKebersihan;
  idSpesies: number;
  namaSpesies: string;
}

export interface KandangReq {
  kode: string;
  zona: string;
  kapasitasMaks: number;
  tipe: TipeKandang;
  idSpesies: number;
}

export interface KebersihanRes {
  id: number;
  idKandang: number;
  namaStaff: string;
  waktu: string;
  kondisi: KondisiKebersihan;
}

export interface HewanRes {
  id: number;
  namaHewan: string;
  umur: number;
  statusKesehatan: StatusKesehatan;
  aktif: boolean;
  idSpesies: number;
  namaSpesies: string;
  idKandang: number;
  kodeKandang: string;
}

export interface HewanReq {
  idSpesies: number;
  idKandang: number;
  namaHewan: string;
  umur: number;
}

export interface HewanUpdateReq {
  namaHewan: string;
  umur: number;
}

export interface PindahRes {
  id: number;
  idHewan: number;
  kandangAsal: string;
  kandangTujuan: string;
  namaStaff: string;
  waktu: string;
  alasan: string | null;
}

export interface KondisiRes {
  id: number;
  idHewan: number;
  namaStaff: string;
  tanggal: string;
  nafsuMakan: string;
  perilaku: string;
}

export interface PenugasanRes {
  id: number;
  idStaff: number;
  namaStaff: string;
  idSpesies: number | null;
  namaSpesies: string | null;
  idKandang: number | null;
  kodeKandang: string | null;
}

// Jadwal & Tukar Shift
export interface JadwalRes {
  id: number;
  idStaff: number;
  namaStaff: string;
  idPenyusun: number;
  tanggal: string;
  shift: Shift;
  dibebaskan: boolean;
}

export interface TukarShiftRes {
  id: number;
  idJadwal: number;
  tanggal: string;
  shift: Shift;
  idPengaju: number;
  namaPengaju: string;
  idPenyetuju: number | null;
  status: StatusTukarShift;
}

// Pakan
export interface TemplateMakanRes {
  id: number;
  idSpesies: number;
  namaSpesies: string;
  idItem: number;
  namaItem: string;
  jamMakan: string;
  takaranPerEkor: number;
}

export interface TugasMakanRes {
  id: number;
  idHewan: number;
  namaHewan: string;
  idTemplate: number;
  namaItem: string;
  tanggal: string;
  jamMakan: string;
  jumlahRencana: number;
  jumlahDiberikan: number | null;
  sisa: number | null;
  status: StatusTugas;
}

export interface GenerateRes {
  tanggal: string;
  tugasBaru: number;
}

export interface RingkasanPakanRes {
  tanggal: string;
  totalTugas: number;
  selesai: number;
  belumSelesai: number;
  totalDiberikan: number;
  totalSisa: number;
  kondisi: KondisiRes[];
}

// Kesehatan
export interface JadwalPeriksaRes {
  id: number;
  idHewan: number;
  namaHewan: string;
  idDokter: number;
  namaDokter: string;
  tanggal: string;
  jenis: JenisPemeriksaan;
  status: StatusJadwalPeriksa;
}

export interface ObatRes {
  idItem: number;
  namaItem: string;
  dosis: string;
  jumlah: number;
}

export interface RekamMedisRes {
  id: number;
  idHewan: number;
  namaHewan: string;
  idDokter: number;
  namaDokter: string;
  tanggal: string;
  jenis: string;
  diagnosis: string;
  tindakan: string;
  namaVaksin: string | null;
  ringkasan: string;
  obat: ObatRes[];
  statusHewan: StatusKesehatan;
  sarankanKarantina: boolean;
}

// Gudang, Permintaan, Pengadaan, Opname
export interface ItemGudangRes {
  id: number;
  namaItem: string;
  jenis: JenisItem;
  satuan: string;
  jumlahStok: number;
  ambangMinimum: number;
  menipis: boolean;
  kadaluarsa: string | null;
}

export interface LogStokRes {
  id: number;
  idItem: number;
  namaItem: string;
  pencatat: string;
  pengambil: string | null;
  idPermintaan: number | null;
  tipe: TipeMutasi;
  sumber: SumberMutasi;
  jumlah: number;
  waktu: string;
}

export interface ItemMintaRes {
  idItem: number;
  namaItem: string;
  diminta: number;
  diserahkan: number | null;
  dikembalikan: number | null;
}

export interface PermintaanRes {
  id: number;
  jenis: JenisItem;
  status: StatusPermintaan;
  idPemohon: number;
  namaPemohon: string;
  namaPenyetuju: string | null;
  namaPenyerah: string | null;
  waktuAjuan: string;
  items: ItemMintaRes[];
}

export interface ItemAdaanRes {
  idItem: number;
  namaItem: string;
  diajukan: number;
  diterima: number | null;
}

export interface PengadaanRes {
  id: number;
  status: StatusPengadaan;
  namaPengaju: string;
  namaPenyetuju: string | null;
  namaPenerima: string | null;
  tanggal: string;
  items: ItemAdaanRes[];
}

export interface DetailOpnameRes {
  idItem: number;
  namaItem: string;
  stokSistem: number;
  stokFisik: number;
  selisih: number;
  alasanKoreksi: string | null;
}

export interface OpnameRes {
  id: number;
  status: StatusOpname;
  namaPelaksana: string;
  namaPemeriksa: string | null;
  tanggal: string;
  detail: DetailOpnameRes[];
}

// Tiket, Laporan, Audit Log
export interface JenisTiketRes {
  id: number;
  namaKategori: string;
  hargaTiket: number;
  aktif: boolean;
}

export interface TransaksiTiketRes {
  id: number;
  idJenisTiket: number;
  namaKategori: string;
  kodeQr: string;
  waktuScan: string;
  statusTiket: StatusTiket;
  hargaSatuan: number;
  namaStaff: string;
}

export interface BarisLaporan {
  namaKategori: string;
  jumlah: number;
  pendapatan: number;
}

export interface LaporanRes {
  dari: string;
  sampai: string;
  totalPengunjung: number;
  totalPendapatan: number;
  perKategori: BarisLaporan[];
  hewanAktif: number;
  jumlahKandang: number;
  itemStokMenipis: number;
  permintaanMenunggu: number;
}

export interface AuditRes {
  id: number;
  idStaff: number | null;
  namaStaff: string;
  aksi: string;
  entitas: string;
  idEntitas: number | null;
  waktu: string;
}
