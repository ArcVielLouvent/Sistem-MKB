import type { RoleStaff } from './types';

export interface ModuleDef {
  path: string;
  label: string;
  group: string;
  title: string;
  description: string;
  endpoint: string;
  /** Kosong berarti semua staf yang login dapat mengakses. */
  roles: RoleStaff[];
}

export const MODULES: ModuleDef[] = [
  {
    path: '/spesies',
    label: 'Spesies',
    group: 'Satwa & Habitat',
    title: 'Master Spesies',
    description: 'Klasifikasi spesies satwa, kategori biologis, dan jenis pakan baku.',
    endpoint: '/api/spesies',
    roles: [],
  },
  {
    path: '/kandang',
    label: 'Kandang',
    group: 'Satwa & Habitat',
    title: 'Kandang & Kebersihan',
    description: 'Kapasitas hunian, zona habitat, dan pencatatan kondisi kebersihan.',
    endpoint: '/api/kandang',
    roles: [],
  },
  {
    path: '/hewan',
    label: 'Hewan',
    group: 'Satwa & Habitat',
    title: 'Data Satwa',
    description: 'Profil satwa aktif, perpindahan kandang, kondisi harian, dan status kesehatan.',
    endpoint: '/api/hewan',
    roles: [],
  },
  {
    path: '/pakan',
    label: 'Pakan',
    group: 'Operasional',
    title: 'Pakan & Tugas Harian',
    description: 'Template takaran makan, jadwal pemberian harian, dan laporan konsumsi.',
    endpoint: '/api/tugas-makan',
    roles: ['ZOOKEEPER', 'KOORDINATOR_ZOOKEEPER'],
  },
  {
    path: '/kesehatan',
    label: 'Kesehatan',
    group: 'Operasional',
    title: 'Kesehatan & Rekam Medis',
    description: 'Jadwal pemeriksaan dokter hewan, tindakan medis, vaksinasi, dan pemakaian obat.',
    endpoint: '/api/rekam-medis',
    roles: ['DOKTER_HEWAN', 'ZOOKEEPER', 'ADMIN'],
  },
  {
    path: '/gudang',
    label: 'Gudang',
    group: 'Gudang & Logistik',
    title: 'Inventaris Gudang',
    description: 'Stok pakan dan obat, peringatan stok menipis, serta log mutasi stok.',
    endpoint: '/api/item-gudang',
    roles: [],
  },
  {
    path: '/permintaan',
    label: 'Permintaan',
    group: 'Gudang & Logistik',
    title: 'Permintaan Pakan & Obat',
    description: 'Alur pengajuan, persetujuan, penyerahan, hingga pengembalian sisa barang.',
    endpoint: '/api/permintaan',
    roles: ['ZOOKEEPER', 'DOKTER_HEWAN', 'STAF_GUDANG', 'KOORDINATOR_ZOOKEEPER', 'KEPALA_GUDANG'],
  },
  {
    path: '/pengadaan',
    label: 'Pengadaan & Opname',
    group: 'Gudang & Logistik',
    title: 'Pengadaan & Stok Opname',
    description: 'Pengadaan barang masuk ke gudang dan pemeriksaan selisih stok fisik.',
    endpoint: '/api/pengadaan',
    roles: ['STAF_GUDANG', 'KEPALA_GUDANG'],
  },
  {
    path: '/staf',
    label: 'Staf',
    group: 'SDM & Jadwal',
    title: 'Manajemen Staf',
    description: 'Akun petugas, peran akses, status aktif, dan spesialisasi dokter hewan.',
    endpoint: '/api/staff',
    roles: ['ADMIN', 'KOORDINATOR_ZOOKEEPER'],
  },
  {
    path: '/jadwal',
    label: 'Jadwal & Area',
    group: 'SDM & Jadwal',
    title: 'Jadwal Jaga, Area & Tukar Shift',
    description: 'Penugasan area kerja, jadwal shift petugas, dan persetujuan tukar shift.',
    endpoint: '/api/jadwal-jaga',
    roles: ['ADMIN', 'KOORDINATOR_ZOOKEEPER', 'ZOOKEEPER', 'DOKTER_HEWAN'],
  },
  {
    path: '/tiket',
    label: 'Tiket',
    group: 'Administrasi',
    title: 'Tiket & Transaksi Pengunjung',
    description: 'Pengaturan jenis tarif tiket, pemindaian QR masuk, dan pembatalan transaksi.',
    endpoint: '/api/transaksi-tiket',
    roles: ['ADMIN'],
  },
  {
    path: '/laporan',
    label: 'Laporan & Audit',
    group: 'Administrasi',
    title: 'Laporan Operasional & Audit Log',
    description: 'Rekapitulasi pendapatan tiket, ringkasan operasional, dan jejak audit sistem.',
    endpoint: '/api/laporan',
    roles: ['ADMIN'],
  },
];
