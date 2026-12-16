import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Pencil, Plus, QrCode, XCircle } from 'lucide-react';
import { api, messageOf } from '../api/client';
import { EmptyState, ErrorAlert, LoadingState, SuccessAlert } from '../components/Feedback';
import { Modal } from '../components/Modal';
import { PageHeader } from '../components/PageHeader';
import { StatusBadge } from '../components/StatusBadge';
import { Tabs } from '../components/Tabs';
import type { JenisTiketRes, TransaksiTiketRes } from '../types';
import { formatDateTime, formatRupiah } from '../utils/format';

type TiketTab = 'transaksi' | 'jenis';

export default function TiketPage() {
  const [tab, setTab] = useState<TiketTab>('transaksi');
  const [jenis, setJenis] = useState<JenisTiketRes[]>([]);
  const [transaksi, setTransaksi] = useState<TransaksiTiketRes[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  // Scan QR form
  const [scanJenisId, setScanJenisId] = useState(0);
  const [kodeQr, setKodeQr] = useState('');

  // Jenis Tiket modal
  const [jenisOpen, setJenisOpen] = useState(false);
  const [editingJenis, setEditingJenis] = useState<JenisTiketRes | null>(null);
  const [namaKategori, setNamaKategori] = useState('');
  const [hargaTiket, setHargaTiket] = useState(25000);
  const [aktif, setAktif] = useState(true);

  const load = useCallback(async () => {
    try {
      const [jRes, tRes] = await Promise.all([
        api.get<JenisTiketRes[]>('/api/jenis-tiket'),
        api.get<TransaksiTiketRes[]>('/api/transaksi-tiket'),
      ]);
      setJenis(jRes);
      setTransaksi(tRes);
      const firstActive = jRes.find((j) => j.aktif) ?? jRes[0];
      if (firstActive) {
        setScanJenisId((prev) => (prev ? prev : firstActive.id));
      }
      setError(null);
    } catch (err) {
      setError(messageOf(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void Promise.resolve().then(load);
  }, [load]);

  async function handleScan(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setNotice(null);
    try {
      const res = await api.post<TransaksiTiketRes>('/api/transaksi-tiket', {
        idJenisTiket: scanJenisId,
        kodeQr: kodeQr.trim(),
      });
      setNotice(`Tiket ${res.kodeQr} (${res.namaKategori}) dicatat.`);
      setKodeQr('');
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function handleBatalTransaksi(id: number) {
    if (!window.confirm('Batalkan transaksi tiket ini?')) return;
    setError(null);
    try {
      await api.post(`/api/transaksi-tiket/${id}/batal`);
      setNotice(`Transaksi tiket #${id} dibatalkan.`);
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  function openCreateJenis() {
    setEditingJenis(null);
    setNamaKategori('');
    setHargaTiket(25000);
    setAktif(true);
    setJenisOpen(true);
  }

  function openEditJenis(j: JenisTiketRes) {
    setEditingJenis(j);
    setNamaKategori(j.namaKategori);
    setHargaTiket(j.hargaTiket);
    setAktif(j.aktif);
    setJenisOpen(true);
  }

  async function handleSaveJenis(e: FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      if (editingJenis) {
        await api.put(`/api/jenis-tiket/${editingJenis.id}`, { namaKategori, hargaTiket, aktif });
        setNotice(`Kategori tiket "${namaKategori}" diperbarui.`);
      } else {
        await api.post('/api/jenis-tiket', { namaKategori, hargaTiket });
        setNotice(`Kategori tiket "${namaKategori}" ditambahkan.`);
      }
      setJenisOpen(false);
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  const activeJenis = jenis.filter((j) => j.aktif);

  return (
    <section className="page">
      <PageHeader
        title="Tiket & Transaksi Pengunjung"
        description="Pencatatan tiket masuk berbasis kode QR dan pengelolaan tarif kategori tiket."
        actions={
          <button type="button" className="btn btn-primary" onClick={openCreateJenis}>
            <Plus size={18} aria-hidden="true" />
            <span>Tambah Kategori Tiket</span>
          </button>
        }
      />

      <ErrorAlert message={error} />
      <SuccessAlert message={notice} />

      <Tabs
        ariaLabel="Bagian modul tiket"
        active={tab}
        onChange={setTab}
        items={[
          { id: 'transaksi', label: `Transaksi & Scan QR (${transaksi.length})` },
          { id: 'jenis', label: `Jenis & Tarif Tiket (${jenis.length})` },
        ]}
      />

      {tab === 'transaksi' ? (
        <div className="panel">
          <h2>Catat Masuk Pengunjung (Scan QR)</h2>
          <form onSubmit={(e) => void handleScan(e)} className="toolbar">
            <div className="toolbar-group">
              <label htmlFor="tk-jenis">Kategori Tiket</label>
              <select
                id="tk-jenis"
                className="select"
                value={scanJenisId}
                onChange={(e) => setScanJenisId(Number(e.target.value))}
                required
              >
                {activeJenis.map((j) => (
                  <option key={j.id} value={j.id}>
                    {j.namaKategori} ({formatRupiah(j.hargaTiket)})
                  </option>
                ))}
              </select>
            </div>
            <div className="toolbar-group grow">
              <label htmlFor="tk-qr">Kode QR Tiket</label>
              <input
                id="tk-qr"
                className="input mono"
                placeholder="Contoh: QR-2026-0001"
                value={kodeQr}
                onChange={(e) => setKodeQr(e.target.value)}
                required
              />
            </div>
            <button type="submit" className="btn btn-primary" disabled={activeJenis.length === 0}>
              <QrCode size={18} aria-hidden="true" />
              <span>Catat Tiket</span>
            </button>
          </form>

          {loading ? (
            <LoadingState />
          ) : transaksi.length === 0 ? (
            <EmptyState title="Belum ada transaksi tiket" />
          ) : (
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Waktu Scan</th>
                    <th>Kode QR</th>
                    <th>Kategori</th>
                    <th>Tarif</th>
                    <th>Petugas</th>
                    <th>Status</th>
                    <th>Aksi</th>
                  </tr>
                </thead>
                <tbody>
                  {transaksi.map((t) => (
                    <tr key={t.id}>
                      <td className="mono">{formatDateTime(t.waktuScan)}</td>
                      <td className="mono">
                        <strong>{t.kodeQr}</strong>
                      </td>
                      <td>{t.namaKategori}</td>
                      <td className="mono">{formatRupiah(t.hargaSatuan)}</td>
                      <td>{t.namaStaff}</td>
                      <td>
                        <StatusBadge value={t.statusTiket} />
                      </td>
                      <td>
                        {t.statusTiket === 'TERPAKAI' ? (
                          <button
                            type="button"
                            className="btn btn-sm btn-danger"
                            onClick={() => void handleBatalTransaksi(t.id)}
                          >
                            <XCircle size={15} aria-hidden="true" />
                            <span>Batalkan</span>
                          </button>
                        ) : (
                          <span className="muted">-</span>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      ) : (
        <div className="panel">
          {loading ? (
            <LoadingState />
          ) : jenis.length === 0 ? (
            <EmptyState title="Belum ada kategori tiket" />
          ) : (
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Kategori</th>
                    <th>Tarif</th>
                    <th>Status</th>
                    <th>Aksi</th>
                  </tr>
                </thead>
                <tbody>
                  {jenis.map((j) => (
                    <tr key={j.id}>
                      <td>
                        <strong>{j.namaKategori}</strong>
                      </td>
                      <td className="mono">{formatRupiah(j.hargaTiket)}</td>
                      <td>
                        <StatusBadge value={j.aktif ? 'AKTIF' : 'NONAKTIF'} label={j.aktif ? 'Aktif' : 'Nonaktif'} />
                      </td>
                      <td>
                        <button type="button" className="btn btn-sm" onClick={() => openEditJenis(j)}>
                          <Pencil size={15} aria-hidden="true" />
                          <span>Ubah</span>
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      <Modal
        open={jenisOpen}
        title={editingJenis ? `Ubah Kategori: ${editingJenis.namaKategori}` : 'Tambah Kategori Tiket'}
        onClose={() => setJenisOpen(false)}
      >
        <form onSubmit={(e) => void handleSaveJenis(e)} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <div className="field">
            <label htmlFor="jt-nama">Nama Kategori</label>
            <input
              id="jt-nama"
              className="input"
              value={namaKategori}
              onChange={(e) => setNamaKategori(e.target.value)}
              required
            />
          </div>
          <div className="field">
            <label htmlFor="jt-harga">Harga Tiket (IDR)</label>
            <input
              id="jt-harga"
              type="number"
              min={0}
              className="input mono"
              value={hargaTiket}
              onChange={(e) => setHargaTiket(Number(e.target.value))}
              required
            />
          </div>
          {editingJenis ? (
            <label className="checkbox-label">
              <input type="checkbox" checked={aktif} onChange={(e) => setAktif(e.target.checked)} />
              <span>Kategori aktif dijual</span>
            </label>
          ) : null}
          <div className="modal-foot" style={{ padding: 0, borderTop: 0 }}>
            <button type="button" className="btn" onClick={() => setJenisOpen(false)}>
              Batal
            </button>
            <button type="submit" className="btn btn-primary">
              Simpan Kategori
            </button>
          </div>
        </form>
      </Modal>
    </section>
  );
}
