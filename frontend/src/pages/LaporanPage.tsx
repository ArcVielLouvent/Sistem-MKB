import { useCallback, useEffect, useState } from 'react';
import { api, buildQuery, messageOf } from '../api/client';
import { EmptyState, ErrorAlert, LoadingState } from '../components/Feedback';
import { PageHeader } from '../components/PageHeader';
import { Tabs } from '../components/Tabs';
import type { AuditRes, LaporanRes } from '../types';
import { formatDateTime, formatRupiah, todayIso } from '../utils/format';

type LapTab = 'laporan' | 'audit';

export default function LaporanPage() {
  const [tab, setTab] = useState<LapTab>('laporan');
  const [dari, setDari] = useState(todayIso());
  const [sampai, setSampai] = useState(todayIso());
  const [laporan, setLaporan] = useState<LaporanRes | null>(null);
  const [audit, setAudit] = useState<AuditRes[]>([]);
  const [auditSearch, setAuditSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    try {
      const [lapRes, audRes] = await Promise.all([
        api.get<LaporanRes>(`/api/laporan${buildQuery({ dari, sampai })}`),
        api.get<AuditRes[]>('/api/audit-log'),
      ]);
      setLaporan(lapRes);
      setAudit(audRes);
      setError(null);
    } catch (err) {
      setError(messageOf(err));
    } finally {
      setLoading(false);
    }
  }, [dari, sampai]);

  useEffect(() => {
    void Promise.resolve().then(load);
  }, [load]);

  const q = auditSearch.trim().toLowerCase();
  const filteredAudit = q
    ? audit.filter(
        (a) =>
          a.namaStaff.toLowerCase().includes(q) ||
          a.aksi.toLowerCase().includes(q) ||
          a.entitas.toLowerCase().includes(q),
      )
    : audit;

  return (
    <section className="page">
      <PageHeader
        title="Laporan Operasional & Audit Log"
        description="Rekapitulasi pendapatan tiket pada rentang tanggal terpilih serta jejak audit perubahan data."
      />

      <ErrorAlert message={error} />

      <Tabs
        ariaLabel="Bagian laporan dan audit"
        active={tab}
        onChange={setTab}
        items={[
          { id: 'laporan', label: 'Laporan Operasional' },
          { id: 'audit', label: `Audit Log (${audit.length})` },
        ]}
      />

      {tab === 'laporan' ? (
        <div className="panel">
          <div className="toolbar">
            <div className="toolbar-group">
              <label htmlFor="lap-dari">Dari Tanggal</label>
              <input
                id="lap-dari"
                type="date"
                className="input mono"
                value={dari}
                onChange={(e) => setDari(e.target.value)}
              />
            </div>
            <div className="toolbar-group">
              <label htmlFor="lap-sampai">Sampai Tanggal</label>
              <input
                id="lap-sampai"
                type="date"
                className="input mono"
                value={sampai}
                onChange={(e) => setSampai(e.target.value)}
              />
            </div>
          </div>

          {loading ? (
            <LoadingState />
          ) : !laporan ? (
            <EmptyState title="Data laporan tidak tersedia" />
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
              <div className="ledger-strip">
                <div className="ledger-cell">
                  <span className="ledger-label">Total Pengunjung</span>
                  <span className="ledger-value">{laporan.totalPengunjung}</span>
                </div>
                <div className="ledger-cell">
                  <span className="ledger-label">Total Pendapatan</span>
                  <span className="ledger-value">{formatRupiah(laporan.totalPendapatan)}</span>
                </div>
                <div className="ledger-cell">
                  <span className="ledger-label">Stok Menipis</span>
                  <span className="ledger-value">{laporan.itemStokMenipis}</span>
                </div>
                <div className="ledger-cell">
                  <span className="ledger-label">Permintaan Menunggu</span>
                  <span className="ledger-value">{laporan.permintaanMenunggu}</span>
                </div>
              </div>

              <h3>Pendapatan per Kategori Tiket</h3>
              {laporan.perKategori.length === 0 ? (
                <EmptyState title="Belum ada transaksi tiket pada rentang tanggal ini" />
              ) : (
                <div className="table-wrap">
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>Kategori Tiket</th>
                        <th>Jumlah Pengunjung</th>
                        <th>Pendapatan</th>
                      </tr>
                    </thead>
                    <tbody>
                      {laporan.perKategori.map((b) => (
                        <tr key={b.namaKategori}>
                          <td>
                            <strong>{b.namaKategori}</strong>
                          </td>
                          <td className="mono">{b.jumlah}</td>
                          <td className="mono">{formatRupiah(b.pendapatan)}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          )}
        </div>
      ) : (
        <div className="panel">
          <div className="toolbar">
            <div className="toolbar-group grow">
              <label htmlFor="audit-search">Cari staf, aksi, atau entitas</label>
              <input
                id="audit-search"
                type="search"
                className="input"
                placeholder="Ketik nama staf, aksi, atau entitas..."
                value={auditSearch}
                onChange={(e) => setAuditSearch(e.target.value)}
              />
            </div>
          </div>

          {loading ? (
            <LoadingState />
          ) : filteredAudit.length === 0 ? (
            <EmptyState title="Tidak ada catatan audit" />
          ) : (
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Waktu</th>
                    <th>Staf</th>
                    <th>Aksi</th>
                    <th>Entitas</th>
                    <th>ID Entitas</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredAudit.map((a) => (
                    <tr key={a.id}>
                      <td className="mono">{formatDateTime(a.waktu)}</td>
                      <td>{a.namaStaff}</td>
                      <td className="mono">{a.aksi}</td>
                      <td>{a.entitas}</td>
                      <td className="mono">{a.idEntitas ?? '-'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}
    </section>
  );
}
