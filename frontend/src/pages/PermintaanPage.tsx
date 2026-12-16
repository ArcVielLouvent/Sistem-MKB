import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Plus, Trash2 } from 'lucide-react';
import { api, messageOf } from '../api/client';
import { useAuth } from '../auth/AuthContext';
import { hasRole } from '../auth/rbac';
import { EmptyState, ErrorAlert, LoadingState, SuccessAlert } from '../components/Feedback';
import { Modal } from '../components/Modal';
import { PageHeader } from '../components/PageHeader';
import { StatusBadge } from '../components/StatusBadge';
import type { ItemGudangRes, JenisItem, PermintaanRes } from '../types';
import { formatDateTime } from '../utils/format';

interface BarisDraft {
  idItem: number;
  jumlah: number;
}

export default function PermintaanPage() {
  const { user } = useAuth();
  const canRequestPakan = hasRole(user, 'ZOOKEEPER');
  const canRequestObat = hasRole(user, 'DOKTER_HEWAN');
  const isKoordinator = hasRole(user, 'KOORDINATOR_ZOOKEEPER');
  const isKepalaGudang = hasRole(user, 'KEPALA_GUDANG');
  const isStafGudang = hasRole(user, 'STAF_GUDANG');

  const [rows, setRows] = useState<PermintaanRes[]>([]);
  const [gudangItems, setGudangItems] = useState<ItemGudangRes[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);
  const [filterStatus, setFilterStatus] = useState('');

  // Ajukan modal
  const [reqOpen, setReqOpen] = useState(false);
  const [reqJenis, setReqJenis] = useState<JenisItem>('PAKAN');
  const [baris, setBaris] = useState<BarisDraft[]>([]);

  // Tolak modal
  const [tolakTarget, setTolakTarget] = useState<PermintaanRes | null>(null);
  const [alasanTolak, setAlasanTolak] = useState('');

  // Kembalikan sisa modal
  const [kembaliTarget, setKembaliTarget] = useState<PermintaanRes | null>(null);
  const [sisaMap, setSisaMap] = useState<Record<number, number>>({});

  const load = useCallback(async () => {
    try {
      const [pRes, gRes] = await Promise.all([
        api.get<PermintaanRes[]>('/api/permintaan'),
        api.get<ItemGudangRes[]>('/api/item-gudang'),
      ]);
      setRows(pRes);
      setGudangItems(gRes);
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

  function openAjukan(jenis: JenisItem) {
    const matching = gudangItems.filter((i) => i.jenis === jenis);
    setReqJenis(jenis);
    setBaris(matching[0] ? [{ idItem: matching[0].id, jumlah: 1 }] : []);
    setReqOpen(true);
  }

  async function handleAjukan(e: FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      const path = reqJenis === 'PAKAN' ? '/api/permintaan/pakan' : '/api/permintaan/obat';
      await api.post(path, { items: baris });
      setNotice(`Permintaan ${reqJenis.toLowerCase()} berhasil diajukan.`);
      setReqOpen(false);
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function runAction(url: string, msg: string) {
    setError(null);
    setNotice(null);
    try {
      await api.post(url);
      setNotice(msg);
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function handleSetuju(id: number) {
    setError(null);
    try {
      await api.put(`/api/permintaan/${id}/setuju`);
      setNotice(`Permintaan #${id} disetujui.`);
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function handleTolak(e: FormEvent) {
    e.preventDefault();
    if (!tolakTarget) return;
    setError(null);
    try {
      await api.put(`/api/permintaan/${tolakTarget.id}/tolak`, { alasan: alasanTolak });
      setNotice(`Permintaan #${tolakTarget.id} ditolak.`);
      setTolakTarget(null);
      setAlasanTolak('');
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function handleKembalikan(e: FormEvent) {
    e.preventDefault();
    if (!kembaliTarget) return;
    setError(null);
    const payload: Record<number, number> = {};
    for (const [k, v] of Object.entries(sisaMap)) {
      if (v > 0) payload[Number(k)] = v;
    }
    try {
      await api.post(`/api/permintaan/${kembaliTarget.id}/kembalikan`, { sisa: payload });
      setNotice(`Pengembalian sisa permintaan #${kembaliTarget.id} dicatat.`);
      setKembaliTarget(null);
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  const filtered = filterStatus ? rows.filter((r) => r.status === filterStatus) : rows;
  const itemsForReq = gudangItems.filter((i) => i.jenis === reqJenis);

  return (
    <section className="page">
      <PageHeader
        title="Permintaan Pakan & Obat"
        description="Pengajuan kebutuhan pakan/obat, persetujuan atasan, penyerahan gudang, hingga pengembalian sisa."
        actions={
          <>
            {canRequestPakan ? (
              <button type="button" className="btn btn-primary" onClick={() => openAjukan('PAKAN')}>
                <Plus size={18} aria-hidden="true" />
                <span>Minta Pakan</span>
              </button>
            ) : null}
            {canRequestObat ? (
              <button type="button" className="btn btn-primary" onClick={() => openAjukan('OBAT')}>
                <Plus size={18} aria-hidden="true" />
                <span>Minta Obat</span>
              </button>
            ) : null}
          </>
        }
      />

      <ErrorAlert message={error} />
      <SuccessAlert message={notice} />

      <div className="panel">
        <div className="toolbar">
          <div className="toolbar-group">
            <label htmlFor="pm-status">Filter Status</label>
            <select
              id="pm-status"
              className="select"
              value={filterStatus}
              onChange={(e) => setFilterStatus(e.target.value)}
            >
              <option value="">Semua Status</option>
              <option value="DIAJUKAN">DIAJUKAN</option>
              <option value="DISETUJUI">DISETUJUI</option>
              <option value="DISERAHKAN">DISERAHKAN</option>
              <option value="DITERIMA">DITERIMA</option>
              <option value="DIKEMBALIKAN">DIKEMBALIKAN</option>
              <option value="SELESAI">SELESAI</option>
              <option value="DITOLAK">DITOLAK</option>
            </select>
          </div>
        </div>

        {loading ? (
          <LoadingState />
        ) : filtered.length === 0 ? (
          <EmptyState title="Tidak ada data permintaan" />
        ) : (
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Jenis</th>
                  <th>Pemohon</th>
                  <th>Waktu Ajuan</th>
                  <th>Daftar Barang</th>
                  <th>Status</th>
                  <th>Aksi</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((p) => {
                  const isOwner = user?.id === p.idPemohon;
                  const canApprove =
                    p.status === 'DIAJUKAN' &&
                    !isOwner &&
                    ((p.jenis === 'PAKAN' && isKoordinator) || (p.jenis === 'OBAT' && isKepalaGudang));

                  return (
                    <tr key={p.id}>
                      <td className="mono">#{p.id}</td>
                      <td>
                        <StatusBadge value={p.jenis} />
                      </td>
                      <td>{p.namaPemohon}</td>
                      <td className="mono">{formatDateTime(p.waktuAjuan)}</td>
                      <td>
                        {p.items.map((it) => `${it.namaItem}: ${it.diminta}`).join(', ')}
                      </td>
                      <td>
                        <StatusBadge value={p.status} />
                      </td>
                      <td>
                        <div className="row-actions">
                          {canApprove ? (
                            <>
                              <button type="button" className="btn btn-sm btn-primary" onClick={() => void handleSetuju(p.id)}>
                                Setujui
                              </button>
                              <button type="button" className="btn btn-sm btn-danger" onClick={() => setTolakTarget(p)}>
                                Tolak
                              </button>
                            </>
                          ) : null}

                          {p.status === 'DISETUJUI' && isStafGudang ? (
                            <button
                              type="button"
                              className="btn btn-sm btn-primary"
                              onClick={() => void runAction(`/api/permintaan/${p.id}/serahkan`, `Permintaan #${p.id} diserahkan.`)}
                            >
                              Serahkan Barang
                            </button>
                          ) : null}

                          {p.status === 'DISERAHKAN' && isOwner ? (
                            <button
                              type="button"
                              className="btn btn-sm btn-primary"
                              onClick={() => void runAction(`/api/permintaan/${p.id}/terima`, `Permintaan #${p.id} diterima.`)}
                            >
                              Konfirmasi Terima
                            </button>
                          ) : null}

                          {p.status === 'DITERIMA' && isOwner ? (
                            <>
                              <button
                                type="button"
                                className="btn btn-sm"
                                onClick={() => {
                                  const init: Record<number, number> = {};
                                  p.items.forEach((it) => {
                                    init[it.idItem] = 0;
                                  });
                                  setSisaMap(init);
                                  setKembaliTarget(p);
                                }}
                              >
                                Kembalikan Sisa
                              </button>
                              <button
                                type="button"
                                className="btn btn-sm btn-primary"
                                onClick={() => void runAction(`/api/permintaan/${p.id}/selesai`, `Permintaan #${p.id} ditandai selesai.`)}
                              >
                                Tandai Selesai
                              </button>
                            </>
                          ) : null}

                          {p.status === 'DIKEMBALIKAN' && isStafGudang ? (
                            <button
                              type="button"
                              className="btn btn-sm btn-primary"
                              onClick={() =>
                                void runAction(`/api/permintaan/${p.id}/terima-kembali`, `Sisa permintaan #${p.id} diterima gudang.`)
                              }
                            >
                              Terima Kembali
                            </button>
                          ) : null}
                        </div>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <Modal open={reqOpen} title={`Ajukan Permintaan ${reqJenis}`} onClose={() => setReqOpen(false)}>
        <form onSubmit={(e) => void handleAjukan(e)} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <h3>Daftar Barang</h3>
            <button
              type="button"
              className="btn btn-sm"
              disabled={itemsForReq.length === 0}
              onClick={() => setBaris((prev) => [...prev, { idItem: itemsForReq[0].id, jumlah: 1 }])}
            >
              <Plus size={14} aria-hidden="true" />
              <span>Tambah Baris</span>
            </button>
          </div>
          {baris.map((b, idx) => (
            <div key={idx} className="toolbar" style={{ alignItems: 'center' }}>
              <select
                aria-label={`Barang baris ${idx + 1}`}
                className="select"
                style={{ flex: 2 }}
                value={b.idItem}
                onChange={(e) =>
                  setBaris((prev) => prev.map((r, i) => (i === idx ? { ...r, idItem: Number(e.target.value) } : r)))
                }
              >
                {itemsForReq.map((it) => (
                  <option key={it.id} value={it.id}>
                    {it.namaItem} (stok {it.jumlahStok} {it.satuan})
                  </option>
                ))}
              </select>
              <input
                aria-label={`Jumlah baris ${idx + 1}`}
                type="number"
                step="0.01"
                min="0.01"
                className="input mono"
                style={{ width: 110 }}
                value={b.jumlah}
                onChange={(e) =>
                  setBaris((prev) => prev.map((r, i) => (i === idx ? { ...r, jumlah: Number(e.target.value) } : r)))
                }
                required
              />
              {baris.length > 1 ? (
                <button
                  type="button"
                  className="btn btn-sm btn-danger"
                  aria-label={`Hapus baris ${idx + 1}`}
                  onClick={() => setBaris((prev) => prev.filter((_, i) => i !== idx))}
                >
                  <Trash2 size={14} aria-hidden="true" />
                </button>
              ) : null}
            </div>
          ))}
          <div className="modal-foot" style={{ padding: 0, borderTop: 0 }}>
            <button type="button" className="btn" onClick={() => setReqOpen(false)}>
              Batal
            </button>
            <button type="submit" className="btn btn-primary" disabled={baris.length === 0}>
              Kirim Permintaan
            </button>
          </div>
        </form>
      </Modal>

      <Modal
        open={Boolean(tolakTarget)}
        title={tolakTarget ? `Tolak Permintaan #${tolakTarget.id}` : 'Tolak Permintaan'}
        onClose={() => setTolakTarget(null)}
      >
        <form onSubmit={(e) => void handleTolak(e)} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <div className="field">
            <label htmlFor="pm-alasan-tolak">Alasan Penolakan</label>
            <textarea
              id="pm-alasan-tolak"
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
              Tolak Permintaan
            </button>
          </div>
        </form>
      </Modal>

      <Modal
        open={Boolean(kembaliTarget)}
        title={kembaliTarget ? `Kembalikan Sisa Permintaan #${kembaliTarget.id}` : 'Kembalikan Sisa'}
        onClose={() => setKembaliTarget(null)}
      >
        <form onSubmit={(e) => void handleKembalikan(e)} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          {kembaliTarget?.items.map((it) => (
            <div key={it.idItem} className="field">
              <label htmlFor={`sisa-${it.idItem}`}>
                Sisa {it.namaItem} (diserahkan: {it.diserahkan ?? it.diminta})
              </label>
              <input
                id={`sisa-${it.idItem}`}
                type="number"
                step="0.01"
                min={0}
                className="input mono"
                value={sisaMap[it.idItem] ?? 0}
                onChange={(e) => setSisaMap((prev) => ({ ...prev, [it.idItem]: Number(e.target.value) }))}
              />
            </div>
          ))}
          <div className="modal-foot" style={{ padding: 0, borderTop: 0 }}>
            <button type="button" className="btn" onClick={() => setKembaliTarget(null)}>
              Batal
            </button>
            <button type="submit" className="btn btn-primary">
              Kirim Sisa ke Gudang
            </button>
          </div>
        </form>
      </Modal>
    </section>
  );
}
