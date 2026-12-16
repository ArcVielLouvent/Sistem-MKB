import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Pencil, Plus, Trash2 } from 'lucide-react';
import { api, messageOf } from '../api/client';
import { useAuth } from '../auth/AuthContext';
import { hasRole } from '../auth/rbac';
import { EmptyState, ErrorAlert, LoadingState, SuccessAlert } from '../components/Feedback';
import { Modal } from '../components/Modal';
import { PageHeader } from '../components/PageHeader';
import { StatusBadge } from '../components/StatusBadge';
import { Tabs } from '../components/Tabs';
import type { ItemGudangRes, JenisItem, LogStokRes } from '../types';
import { formatDateTime } from '../utils/format';

type GudangTab = 'inventaris' | 'log';

export default function GudangPage() {
  const { user } = useAuth();
  const isStafGudang = hasRole(user, 'STAF_GUDANG');
  const canViewLog = hasRole(user, 'KEPALA_GUDANG', 'ADMIN');

  const [tab, setTab] = useState<GudangTab>('inventaris');
  const [items, setItems] = useState<ItemGudangRes[]>([]);
  const [logs, setLogs] = useState<LogStokRes[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  const [filterJenis, setFilterJenis] = useState('');
  const [onlyMenipis, setOnlyMenipis] = useState(false);

  // Create / Edit modal
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<ItemGudangRes | null>(null);
  const [jenis, setJenis] = useState<JenisItem>('PAKAN');
  const [namaItem, setNamaItem] = useState('');
  const [satuan, setSatuan] = useState('kg');
  const [stokAwal, setStokAwal] = useState(0);
  const [ambangMinimum, setAmbangMinimum] = useState(5);
  const [kadaluarsa, setKadaluarsa] = useState('');
  const [formError, setFormError] = useState<string | null>(null);

  const load = useCallback(async () => {
    try {
      const endpoint = onlyMenipis ? '/api/item-gudang/menipis' : '/api/item-gudang';
      const itemData = await api.get<ItemGudangRes[]>(endpoint);
      setItems(itemData);

      if (canViewLog) {
        const logData = await api.get<LogStokRes[]>('/api/log-stok');
        setLogs(logData);
      }
      setError(null);
    } catch (err) {
      setError(messageOf(err));
    } finally {
      setLoading(false);
    }
  }, [onlyMenipis, canViewLog]);

  useEffect(() => {
    void Promise.resolve().then(load);
  }, [load]);

  function openCreate() {
    setEditing(null);
    setJenis('PAKAN');
    setNamaItem('');
    setSatuan('kg');
    setStokAwal(0);
    setAmbangMinimum(5);
    setKadaluarsa('');
    setFormError(null);
    setError(null);
    setModalOpen(true);
  }

  function openEdit(item: ItemGudangRes) {
    setEditing(item);
    setJenis(item.jenis);
    setNamaItem(item.namaItem);
    setSatuan(item.satuan);
    setAmbangMinimum(item.ambangMinimum);
    setKadaluarsa(item.kadaluarsa ?? '');
    setFormError(null);
    setError(null);
    setModalOpen(true);
  }

  async function handleSave(e: FormEvent) {
    e.preventDefault();
    setFormError(null);
    try {
      if (editing) {
        await api.put(`/api/item-gudang/${editing.id}`, {
          namaItem,
          satuan,
          ambangMinimum,
          kadaluarsa: kadaluarsa || null,
        });
        setNotice(`Barang "${namaItem}" diperbarui.`);
      } else {
        await api.post('/api/item-gudang', {
          jenis,
          namaItem,
          satuan,
          stokAwal,
          ambangMinimum,
          kadaluarsa: kadaluarsa || null,
        });
        setNotice(`Barang "${namaItem}" ditambahkan.`);
      }
      setModalOpen(false);
      await load();
    } catch (err) {
      setFormError(messageOf(err));
    }
  }

  async function handleDelete(item: ItemGudangRes) {
    if (!window.confirm(`Hapus barang "${item.namaItem}" dari gudang?`)) return;
    setError(null);
    try {
      await api.remove(`/api/item-gudang/${item.id}`);
      setNotice(`Barang "${item.namaItem}" dihapus.`);
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  const filteredItems = filterJenis ? items.filter((i) => i.jenis === filterJenis) : items;

  return (
    <section className="page">
      <PageHeader
        title="Inventaris Gudang"
        description="Stok pakan dan obat, pemantauan ambang minimum, serta riwayat mutasi stok."
        actions={
          isStafGudang ? (
            <button type="button" className="btn btn-primary" onClick={openCreate}>
              <Plus size={18} aria-hidden="true" />
              <span>Tambah Barang</span>
            </button>
          ) : null
        }
      />

      <ErrorAlert message={error} />
      <SuccessAlert message={notice} />

      {canViewLog ? (
        <Tabs
          ariaLabel="Bagian modul gudang"
          active={tab}
          onChange={setTab}
          items={[
            { id: 'inventaris', label: `Daftar Barang (${filteredItems.length})` },
            { id: 'log', label: `Log Mutasi Stok (${logs.length})` },
          ]}
        />
      ) : null}

      <div className="panel">
        {tab === 'inventaris' ? (
          <>
            <div className="toolbar">
              <div className="toolbar-group">
                <label htmlFor="gd-jenis">Jenis Barang</label>
                <select
                  id="gd-jenis"
                  className="select"
                  value={filterJenis}
                  onChange={(e) => setFilterJenis(e.target.value)}
                >
                  <option value="">Semua Jenis</option>
                  <option value="PAKAN">PAKAN</option>
                  <option value="OBAT">OBAT</option>
                </select>
              </div>
              <label className="checkbox-label">
                <input
                  type="checkbox"
                  checked={onlyMenipis}
                  onChange={(e) => setOnlyMenipis(e.target.checked)}
                />
                <span>Hanya stok menipis</span>
              </label>
            </div>

            {loading ? (
              <LoadingState />
            ) : filteredItems.length === 0 ? (
              <EmptyState title="Tidak ada barang di gudang sesuai filter" />
            ) : (
              <div className="table-wrap">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Nama Barang</th>
                      <th>Jenis</th>
                      <th>Stok</th>
                      <th>Ambang Min</th>
                      <th>Kadaluarsa</th>
                      <th>Status</th>
                      {isStafGudang ? <th>Aksi</th> : null}
                    </tr>
                  </thead>
                  <tbody>
                    {filteredItems.map((i) => (
                      <tr key={i.id}>
                        <td>
                          <strong>{i.namaItem}</strong>
                        </td>
                        <td>
                          <StatusBadge value={i.jenis} />
                        </td>
                        <td className="mono">
                          {i.jumlahStok} {i.satuan}
                        </td>
                        <td className="mono">
                          {i.ambangMinimum} {i.satuan}
                        </td>
                        <td className="mono">{i.kadaluarsa ?? '-'}</td>
                        <td>
                          <StatusBadge value={i.menipis ? 'MENIPIS' : 'AKTIF'} label={i.menipis ? 'Menipis' : 'Aman'} />
                        </td>
                        {isStafGudang ? (
                          <td>
                            <div className="row-actions">
                              <button type="button" className="btn btn-sm" onClick={() => openEdit(i)}>
                                <Pencil size={15} aria-hidden="true" />
                                <span>Ubah</span>
                              </button>
                              <button
                                type="button"
                                className="btn btn-sm btn-danger"
                                onClick={() => void handleDelete(i)}
                              >
                                <Trash2 size={15} aria-hidden="true" />
                                <span>Hapus</span>
                              </button>
                            </div>
                          </td>
                        ) : null}
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </>
        ) : loading ? (
          <LoadingState />
        ) : logs.length === 0 ? (
          <EmptyState title="Belum ada log mutasi stok" />
        ) : (
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Waktu</th>
                  <th>Barang</th>
                  <th>Tipe</th>
                  <th>Sumber</th>
                  <th>Jumlah</th>
                  <th>Pencatat</th>
                  <th>Pengambil</th>
                </tr>
              </thead>
              <tbody>
                {logs.map((l) => (
                  <tr key={l.id}>
                    <td className="mono">{formatDateTime(l.waktu)}</td>
                    <td>
                      <strong>{l.namaItem}</strong>
                    </td>
                    <td>
                      <StatusBadge value={l.tipe} />
                    </td>
                    <td>{l.sumber}</td>
                    <td className="mono">{l.jumlah}</td>
                    <td>{l.pencatat}</td>
                    <td>{l.pengambil ?? '-'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <Modal open={modalOpen} title={editing ? `Ubah ${editing.namaItem}` : 'Tambah Barang Gudang'} onClose={() => setModalOpen(false)}>
        <ErrorAlert message={formError} />
        <form onSubmit={(e) => void handleSave(e)} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          {!editing ? (
            <div className="field">
              <label htmlFor="it-jenis">Jenis</label>
              <select id="it-jenis" className="select" value={jenis} onChange={(e) => setJenis(e.target.value as JenisItem)}>
                <option value="PAKAN">PAKAN</option>
                <option value="OBAT">OBAT</option>
              </select>
            </div>
          ) : null}

          <div className="form-grid">
            <div className="field">
              <label htmlFor="it-nama">Nama Barang</label>
              <input id="it-nama" className="input" value={namaItem} onChange={(e) => setNamaItem(e.target.value)} required />
            </div>
            <div className="field">
              <label htmlFor="it-satuan">Satuan</label>
              <input id="it-satuan" className="input" value={satuan} onChange={(e) => setSatuan(e.target.value)} required />
            </div>
          </div>

          <div className="form-grid">
            {!editing ? (
              <div className="field">
                <label htmlFor="it-stok">Stok Awal</label>
                <input
                  id="it-stok"
                  type="number"
                  step="0.01"
                  min={0}
                  className="input mono"
                  value={stokAwal}
                  onChange={(e) => setStokAwal(Number(e.target.value))}
                  required
                />
              </div>
            ) : null}
            <div className="field">
              <label htmlFor="it-ambang">Ambang Minimum</label>
              <input
                id="it-ambang"
                type="number"
                step="0.01"
                min={0}
                className="input mono"
                value={ambangMinimum}
                onChange={(e) => setAmbangMinimum(Number(e.target.value))}
                required
              />
            </div>
            <div className="field">
              <label htmlFor="it-kadaluarsa">Tanggal Kadaluarsa (opsional)</label>
              <input
                id="it-kadaluarsa"
                type="date"
                className="input mono"
                value={kadaluarsa}
                onChange={(e) => setKadaluarsa(e.target.value)}
              />
            </div>
          </div>

          <div className="modal-foot" style={{ padding: 0, borderTop: 0 }}>
            <button type="button" className="btn" onClick={() => setModalOpen(false)}>
              Batal
            </button>
            <button type="submit" className="btn btn-primary">
              Simpan Barang
            </button>
          </div>
        </form>
      </Modal>
    </section>
  );
}
