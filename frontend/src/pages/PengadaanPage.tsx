import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Plus, Trash2 } from 'lucide-react';
import { api, messageOf } from '../api/client';
import { useAuth } from '../auth/AuthContext';
import { hasRole } from '../auth/rbac';
import { EmptyState, ErrorAlert, LoadingState, SuccessAlert } from '../components/Feedback';
import { Modal } from '../components/Modal';
import { PageHeader } from '../components/PageHeader';
import { StatusBadge } from '../components/StatusBadge';
import { Tabs } from '../components/Tabs';
import type { ItemGudangRes, OpnameRes, PengadaanRes } from '../types';

type TabKey = 'pengadaan' | 'opname';

export default function PengadaanPage() {
  const { user } = useAuth();
  const isStafGudang = hasRole(user, 'STAF_GUDANG');
  const isKepala = hasRole(user, 'KEPALA_GUDANG');

  const [tab, setTab] = useState<TabKey>('pengadaan');
  const [pengadaan, setPengadaan] = useState<PengadaanRes[]>([]);
  const [opname, setOpname] = useState<OpnameRes[]>([]);
  const [items, setItems] = useState<ItemGudangRes[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  // Pengadaan modal
  const [adaanOpen, setAdaanOpen] = useState(false);
  const [adaanBaris, setAdaanBaris] = useState<{ idItem: number; jumlah: number }[]>([]);

  // Tolak pengadaan
  const [tolakTarget, setTolakTarget] = useState<PengadaanRes | null>(null);
  const [alasanTolak, setAlasanTolak] = useState('');

  // Opname modal
  const [opnameOpen, setOpnameOpen] = useState(false);
  const [hitungan, setHitungan] = useState<Record<number, number>>({});

  // Periksa opname modal
  const [periksaTarget, setPeriksaTarget] = useState<OpnameRes | null>(null);
  const [alasanSelisih, setAlasanSelisih] = useState<Record<number, string>>({});

  const load = useCallback(async () => {
    try {
      const [pRes, oRes, iRes] = await Promise.all([
        api.get<PengadaanRes[]>('/api/pengadaan'),
        api.get<OpnameRes[]>('/api/stok-opname'),
        api.get<ItemGudangRes[]>('/api/item-gudang'),
      ]);
      setPengadaan(pRes);
      setOpname(oRes);
      setItems(iRes);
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

  function openNewAdaan() {
    setAdaanBaris(items[0] ? [{ idItem: items[0].id, jumlah: 10 }] : []);
    setAdaanOpen(true);
  }

  async function handleSaveAdaan(e: FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      await api.post('/api/pengadaan', { items: adaanBaris });
      setNotice('Pengajuan pengadaan berhasil dibuat.');
      setAdaanOpen(false);
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function handleSetujuAdaan(id: number) {
    setError(null);
    try {
      await api.put(`/api/pengadaan/${id}/setuju`);
      setNotice(`Pengadaan #${id} disetujui.`);
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function handleTolakAdaan(e: FormEvent) {
    e.preventDefault();
    if (!tolakTarget) return;
    setError(null);
    try {
      await api.put(`/api/pengadaan/${tolakTarget.id}/tolak`, { alasan: alasanTolak });
      setNotice(`Pengadaan #${tolakTarget.id} ditolak.`);
      setTolakTarget(null);
      setAlasanTolak('');
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function handleTerimaAdaan(id: number) {
    setError(null);
    try {
      await api.post(`/api/pengadaan/${id}/terima`, { diterima: {} });
      setNotice(`Pengadaan #${id} diterima dan stok diperbarui.`);
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  function openNewOpname() {
    const init: Record<number, number> = {};
    items.forEach((it) => {
      init[it.id] = it.jumlahStok;
    });
    setHitungan(init);
    setOpnameOpen(true);
  }

  async function handleSaveOpname(e: FormEvent) {
    e.preventDefault();
    setError(null);
    const rows = items.map((it) => ({ idItem: it.id, jumlah: hitungan[it.id] ?? 0 }));
    try {
      await api.post('/api/stok-opname', { hitungan: rows });
      setNotice('Hasil hitung stok opname dicatat.');
      setOpnameOpen(false);
      setTab('opname');
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function handlePeriksaOpname(e: FormEvent) {
    e.preventDefault();
    if (!periksaTarget) return;
    setError(null);
    try {
      await api.post(`/api/stok-opname/${periksaTarget.id}/periksa`, { alasan: alasanSelisih });
      setNotice(`Stok opname #${periksaTarget.id} diperiksa dan disahkan.`);
      setPeriksaTarget(null);
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  return (
    <section className="page">
      <PageHeader
        title="Pengadaan & Stok Opname"
        description="Pengadaan barang masuk ke gudang dan pencocokan stok fisik berkala."
        actions={
          isStafGudang ? (
            <>
              <button type="button" className="btn" onClick={openNewOpname} disabled={items.length === 0}>
                <Plus size={18} aria-hidden="true" />
                <span>Input Stok Opname</span>
              </button>
              <button type="button" className="btn btn-primary" onClick={openNewAdaan} disabled={items.length === 0}>
                <Plus size={18} aria-hidden="true" />
                <span>Ajukan Pengadaan</span>
              </button>
            </>
          ) : null
        }
      />

      <ErrorAlert message={error} />
      <SuccessAlert message={notice} />

      <Tabs
        ariaLabel="Bagian pengadaan dan opname"
        active={tab}
        onChange={setTab}
        items={[
          { id: 'pengadaan', label: `Pengadaan (${pengadaan.length})` },
          { id: 'opname', label: `Stok Opname (${opname.length})` },
        ]}
      />

      <div className="panel">
        {loading ? (
          <LoadingState />
        ) : tab === 'pengadaan' ? (
          pengadaan.length === 0 ? (
            <EmptyState title="Belum ada pengajuan pengadaan" />
          ) : (
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Tanggal</th>
                    <th>Pengaju</th>
                    <th>Daftar Barang</th>
                    <th>Status</th>
                    <th>Aksi</th>
                  </tr>
                </thead>
                <tbody>
                  {pengadaan.map((p) => (
                    <tr key={p.id}>
                      <td className="mono">#{p.id}</td>
                      <td className="mono">{p.tanggal}</td>
                      <td>{p.namaPengaju}</td>
                      <td>{p.items.map((it) => `${it.namaItem}: ${it.diajukan}`).join(', ')}</td>
                      <td>
                        <StatusBadge value={p.status} />
                      </td>
                      <td>
                        <div className="row-actions">
                          {p.status === 'DIAJUKAN' && isKepala && user?.nama !== p.namaPengaju ? (
                            <>
                              <button type="button" className="btn btn-sm btn-primary" onClick={() => void handleSetujuAdaan(p.id)}>
                                Setujui
                              </button>
                              <button type="button" className="btn btn-sm btn-danger" onClick={() => setTolakTarget(p)}>
                                Tolak
                              </button>
                            </>
                          ) : null}
                          {p.status === 'DISETUJUI' && isStafGudang ? (
                            <button type="button" className="btn btn-sm btn-primary" onClick={() => void handleTerimaAdaan(p.id)}>
                              Terima Barang
                            </button>
                          ) : null}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )
        ) : opname.length === 0 ? (
          <EmptyState title="Belum ada catatan stok opname" />
        ) : (
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Tanggal</th>
                  <th>Pelaksana</th>
                  <th>Pemeriksa</th>
                  <th>Ringkasan Selisih</th>
                  <th>Status</th>
                  {isKepala ? <th>Aksi</th> : null}
                </tr>
              </thead>
              <tbody>
                {opname.map((o) => {
                  const selisihCount = o.detail.filter((d) => d.selisih !== 0).length;
                  return (
                    <tr key={o.id}>
                      <td className="mono">#{o.id}</td>
                      <td className="mono">{o.tanggal}</td>
                      <td>{o.namaPelaksana}</td>
                      <td>{o.namaPemeriksa ?? '-'}</td>
                      <td className="mono">{selisihCount} item berselisih</td>
                      <td>
                        <StatusBadge value={o.status} />
                      </td>
                      {isKepala ? (
                        <td>
                          {o.status === 'DIHITUNG' ? (
                            <button
                              type="button"
                              className="btn btn-sm btn-primary"
                              onClick={() => {
                                const init: Record<number, string> = {};
                                o.detail
                                  .filter((d) => d.selisih !== 0)
                                  .forEach((d) => {
                                    init[d.idItem] = d.alasanKoreksi ?? '';
                                  });
                                setAlasanSelisih(init);
                                setPeriksaTarget(o);
                              }}
                            >
                              Periksa
                            </button>
                          ) : (
                            <span className="muted">Selesai</span>
                          )}
                        </td>
                      ) : null}
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <Modal open={adaanOpen} title="Ajukan Pengadaan Barang" onClose={() => setAdaanOpen(false)}>
        <form onSubmit={(e) => void handleSaveAdaan(e)} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <h3>Daftar Barang</h3>
            <button
              type="button"
              className="btn btn-sm"
              onClick={() => setAdaanBaris((prev) => [...prev, { idItem: items[0].id, jumlah: 10 }])}
            >
              <Plus size={14} aria-hidden="true" />
              <span>Tambah Baris</span>
            </button>
          </div>
          {adaanBaris.map((b, idx) => (
            <div key={idx} className="toolbar" style={{ alignItems: 'center' }}>
              <select
                aria-label={`Barang pengadaan ${idx + 1}`}
                className="select"
                style={{ flex: 2 }}
                value={b.idItem}
                onChange={(e) =>
                  setAdaanBaris((prev) => prev.map((r, i) => (i === idx ? { ...r, idItem: Number(e.target.value) } : r)))
                }
              >
                {items.map((it) => (
                  <option key={it.id} value={it.id}>
                    {it.namaItem} ({it.satuan})
                  </option>
                ))}
              </select>
              <input
                aria-label={`Jumlah pengadaan ${idx + 1}`}
                type="number"
                step="0.01"
                min="0.01"
                className="input mono"
                style={{ width: 110 }}
                value={b.jumlah}
                onChange={(e) =>
                  setAdaanBaris((prev) => prev.map((r, i) => (i === idx ? { ...r, jumlah: Number(e.target.value) } : r)))
                }
                required
              />
              {adaanBaris.length > 1 ? (
                <button
                  type="button"
                  className="btn btn-sm btn-danger"
                  aria-label={`Hapus baris ${idx + 1}`}
                  onClick={() => setAdaanBaris((prev) => prev.filter((_, i) => i !== idx))}
                >
                  <Trash2 size={14} aria-hidden="true" />
                </button>
              ) : null}
            </div>
          ))}
          <div className="modal-foot" style={{ padding: 0, borderTop: 0 }}>
            <button type="button" className="btn" onClick={() => setAdaanOpen(false)}>
              Batal
            </button>
            <button type="submit" className="btn btn-primary">
              Ajukan Pengadaan
            </button>
          </div>
        </form>
      </Modal>

      <Modal
        open={Boolean(tolakTarget)}
        title={tolakTarget ? `Tolak Pengadaan #${tolakTarget.id}` : 'Tolak Pengadaan'}
        onClose={() => setTolakTarget(null)}
      >
        <form onSubmit={(e) => void handleTolakAdaan(e)} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <div className="field">
            <label htmlFor="pg-alasan">Alasan Penolakan</label>
            <textarea
              id="pg-alasan"
              className="textarea"
              value={alasanTolak}
              onChange={(e) => setAlasanTolak(e.target.value)}
              required
            />
          </div>
          <div className="modal-foot" style={{ padding: 0, borderTop: 0 }}>
            <button type="button" className="btn" onClick={() => setTolakTarget(null)}>
              Batal
            </button>
            <button type="submit" className="btn btn-danger">
              Tolak Pengadaan
            </button>
          </div>
        </form>
      </Modal>

      <Modal open={opnameOpen} title="Input Hitungan Fisik Stok Opname" onClose={() => setOpnameOpen(false)}>
        <form onSubmit={(e) => void handleSaveOpname(e)} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          {items.map((it) => (
            <div key={it.id} className="field">
              <label htmlFor={`op-${it.id}`}>
                {it.namaItem} (stok sistem: {it.jumlahStok} {it.satuan})
              </label>
              <input
                id={`op-${it.id}`}
                type="number"
                step="0.01"
                min={0}
                className="input mono"
                value={hitungan[it.id] ?? 0}
                onChange={(e) => setHitungan((prev) => ({ ...prev, [it.id]: Number(e.target.value) }))}
                required
              />
            </div>
          ))}
          <div className="modal-foot" style={{ padding: 0, borderTop: 0 }}>
            <button type="button" className="btn" onClick={() => setOpnameOpen(false)}>
              Batal
            </button>
            <button type="submit" className="btn btn-primary">
              Simpan Hitungan
            </button>
          </div>
        </form>
      </Modal>

      <Modal
        open={Boolean(periksaTarget)}
        title={periksaTarget ? `Periksa Opname #${periksaTarget.id}` : 'Periksa Opname'}
        onClose={() => setPeriksaTarget(null)}
      >
        <form onSubmit={(e) => void handlePeriksaOpname(e)} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          {periksaTarget?.detail.map((d) => (
            <div key={d.idItem} style={{ borderBottom: '1px solid var(--line)', paddingBottom: '0.75rem' }}>
              <div>
                <strong>{d.namaItem}</strong>
              </div>
              <div className="muted mono" style={{ fontSize: '0.88rem' }}>
                Sistem: {d.stokSistem} | Fisik: {d.stokFisik} | Selisih: {d.selisih}
              </div>
              {d.selisih !== 0 ? (
                <div className="field" style={{ marginTop: '0.5rem' }}>
                  <label htmlFor={`als-${d.idItem}`}>Alasan Selisih (wajib)</label>
                  <input
                    id={`als-${d.idItem}`}
                    className="input"
                    value={alasanSelisih[d.idItem] ?? ''}
                    onChange={(e) => setAlasanSelisih((prev) => ({ ...prev, [d.idItem]: e.target.value }))}
                    required
                  />
                </div>
              ) : null}
            </div>
          ))}
          <div className="modal-foot" style={{ padding: 0, borderTop: 0 }}>
            <button type="button" className="btn" onClick={() => setPeriksaTarget(null)}>
              Batal
            </button>
            <button type="submit" className="btn btn-primary">
              Sahkan Opname
            </button>
          </div>
        </form>
      </Modal>
    </section>
  );
}
