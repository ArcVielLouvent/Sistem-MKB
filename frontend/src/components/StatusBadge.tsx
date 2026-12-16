type Tone = 'ok' | 'warn' | 'danger' | 'info' | 'neutral';

const TONE_BY_STATUS: Record<string, Tone> = {
  SEHAT: 'ok',
  BERSIH: 'ok',
  SELESAI: 'ok',
  DISETUJUI: 'ok',
  DITERIMA: 'ok',
  DIPERIKSA: 'ok',
  TERPAKAI: 'ok',
  AKTIF: 'ok',
  MASUK: 'ok',

  PEMULIHAN: 'warn',
  DIAJUKAN: 'warn',
  TERJADWAL: 'warn',
  DIHITUNG: 'warn',
  MENIPIS: 'warn',
  KOREKSI: 'warn',

  SAKIT: 'danger',
  MENULAR: 'danger',
  KOTOR: 'danger',
  DITOLAK: 'danger',
  DIBATALKAN: 'danger',
  NONAKTIF: 'danger',
  KELUAR: 'danger',

  KARANTINA: 'info',
  DISERAHKAN: 'info',
  DIKEMBALIKAN: 'info',
  PAKAN: 'info',
  OBAT: 'info',
  REGULER: 'neutral',
};

export function StatusBadge({ value, label }: { value: string; label?: string }) {
  const tone = TONE_BY_STATUS[value] ?? 'neutral';
  return <span className={`badge badge-${tone}`}>{label ?? value}</span>;
}
