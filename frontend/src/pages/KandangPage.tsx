import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Pencil, Plus, Sparkles, Trash2 } from 'lucide-react';
import { api, fieldErrorsOf, messageOf } from '../api/client';
import { useAuth } from '../auth/AuthContext';
import { hasRole } from '../auth/rbac';
import { EmptyState, ErrorAlert, LoadingState, SuccessAlert } from '../components/Feedback';
import { Modal } from '../components/Modal';
import { PageHeader } from '../components/PageHeader';
import { StatusBadge } from '../components/StatusBadge';
import type { KandangReq, KandangRes, KondisiKebersihan, SpesiesRes, TipeKandang } from '../types';

export default function KandangPage() {
  const { user } = useAuth();
  const isKoordinator = hasRole(user, 'KOORDINATOR_ZOOKEEPER');
  const isZookeeper = hasRole(user, 'ZOOKEEPER');

  const [rows, setRows] = useState<KandangRes[]>([]);
  const [spesiesList, setSpesiesList] = useState<SpesiesRes[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  const [filterTipe, setFilterTipe] = useState<string>('');
  const [filterKebersihan, setFilterKebersihan] = useState<string>('');

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<KandangRes | null>(null);
  const [form, setForm] = useState<KandangReq>({
    kode: '',
    zona: '',
    kapasitasMaks: 1,
    tipe: 'REGULER',
    idSpesies: 0,
  });
  const [formError, setFormError] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [saving, setSaving] = useState(false);

  const [cleanTarget, setCleanTarget] = useState<KandangRes | null>(null);
  const [kondisi, setKondisi] = useState<KondisiKebersihan>('BERSIH');
  const [cleanSaving, setCleanSaving] = useState(false);

  const load = useCallback(async () => {
    try {
      const [kandang, spesies] = await Promise.all([
        api.get<KandangRes[]>('/api/kandang'),
        api.get<SpesiesRes[]>('/api/spesies'),
      ]);
      setRows(kandang);
      setSpesiesList(spesies);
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

  function openCreate() {
    setEditing(null);
    setForm({
      kode: '',
      zona: '',
      kapasitasMaks: 2,
      tipe: 'REGULER',
      idSpesies: spesiesList[0]?.id ?? 0,
    });
    setFormError(null);
    setFieldErrors({});
    setModalOpen(true);
  }

  function openEdit(k: KandangRes) {
    setEditing(k);
    setForm({
      kode: k.kode,
      zona: k.zona,
      kapasitasMaks: k.kapasitasMaks,
      tipe: k.tipe,
      idSpesies: k.idSpesies,
    });
    setFormError(null);
    setFieldErrors({});
    setModalOpen(true);
  }

  async function handleSave(e: FormEvent) {
    e.preventDefault();
    setSaving(true);
    setFormError(null);
    setFieldErrors({});
    try {
      if (editing) {
        await api.put(`/api/kandang/${editing.id}`, form);
        setNotice(`Kandang ${form.kode} diperbarui.`);
      } else {
        await api.post('/api/kandang', form);
        setNotice(`Kandang ${form.kode} ditambahkan.`);
      }
      setModalOpen(false);
      await load();
    } catch (err) {
      setFormError(messageOf(err));
      setFieldErrors(fieldErrorsOf(err));
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete(k: KandangRes) {
    if (!window.confirm(`Hapus kandang ${k.kode}?`)) return;
    setError(null);
    setNotice(null);
    try {
      await api.remove(`/api/kandang/${k.id}`);
      setNotice(`Kandang ${k.kode} dihapus.`);
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function handleCleanSubmit(e: FormEvent) {
    e.preventDefault();
    if (!cleanTarget) return;
    setCleanSaving(true);
    setError(null);
    try {
      await api.post(`/api/kandang/${cleanTarget.id}/kebersihan`, { kondisi });
      setNotice(`Kebersihan kandang ${cleanTarget.kode} dicatat sebagai ${kondisi}.`);
      setCleanTarget(null);
      await load();
    } catch (err) {
      setError(messageOf(err));
    } finally {
      setCleanSaving(false);
    }
  }

  const filtered = rows.filter((r) => {
    if (filterTipe && r.tipe !== filterTipe) return false;
    if (filterKebersihan && r.statusKebersihan !== filterKebersihan) return false;
    return true;
  });

  return (
    <section className="page">
      <PageHeader
        title="Kandang & Kebersihan"
        description="Pemantauan kapasitas hunian satwa, zona habitat, dan status kebersihan kandang."
        actions={
          isKoordinator ? (
            <button type="button" className="btn btn-primary" onClick={openCreate} disabled={spesiesList.length === 0}>
              <Plus size={18} aria-hidden="true" />
              <span>Tambah Kandang</span>
            </button>
          ) : null
        }
      />

      <ErrorAlert message={error} />
      <SuccessAlert message={notice} />

      <div className="panel">
        <div className="toolbar">
          <div className="toolbar-group">
            <label htmlFor="filter-tipe-kandang">Tipe Kandang</label>
            <select
              id="filter-tipe-kandang"
              className="select"
              value={filterTipe}
              onChange={(e) => setFilterTipe(e.target.value)}
            >
              <option value="">Semua Tipe</option>
              <option value="REGULER">REGULER</option>
              <option value="KARANTINA">KARANTINA</option>
            </select>
          </div>
          <div className="toolbar-group">
            <label htmlFor="filter-kebersihan">Kebersihan</label>
            <select
              id="filter-kebersihan"
              className="select"
              value={filterKebersihan}
              onChange={(e) => setFilterKebersihan(e.target.value)}
            >
              <option value="">Semua Kondisi</option>
              <option value="BERSIH">BERSIH</option>
              <option value="KOTOR">KOTOR</option>
            </select>
          </div>
        </div>

        {loading ? (
          <LoadingState />
        ) : filtered.length === 0 ? (
          <EmptyState title="Tidak ada kandang sesuai filter" />
        ) : (
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Kode</th>
                  <th>Zona</th>
                  <th>Spesies Peruntukan</th>
                  <th>Tipe</th>
                  <th>Terisi / Maks</th>
                  <th>Kebersihan</th>
                  {isZookeeper || isKoordinator ? <th>Aksi</th> : null}
                </tr>
              </thead>
              <tbody>
                {filtered.map((k) => {
                  const terisi = k.kapasitasMaks - k.sisaKapasitas;
                  return (
                    <tr key={k.id}>
                      <td className="mono">
                        <strong>{k.kode}</strong>
                      </td>
                      <td>{k.zona}</td>
                      <td>{k.namaSpesies}</td>
                      <td>
                        <StatusBadge value={k.tipe} />
                      </td>
                      <td className="mono">
                        {terisi} / {k.kapasitasMaks}
                      </td>
                      <td>
                        <StatusBadge value={k.statusKebersihan} />
                      </td>
                      {isZookeeper || isKoordinator ? (
                        <td>
                          <div className="row-actions">
                            {isZookeeper ? (
                              <button
                                type="button"
                                className="btn btn-sm"
                                onClick={() => {
                                  setCleanTarget(k);
                                  setKondisi(k.statusKebersihan);
                                }}
                              >
                                <Sparkles size={15} aria-hidden="true" />
                                <span>Catat Kebersihan</span>
                              </button>
                            ) : null}
                            {isKoordinator ? (
                              <>
                                <button type="button" className="btn btn-sm" onClick={() => openEdit(k)}>
                                  <Pencil size={15} aria-hidden="true" />
                                  <span>Ubah</span>
                                </button>
                                <button
                                  type="button"
                                  className="btn btn-sm btn-danger"
                                  onClick={() => void handleDelete(k)}
                                >
                                  <Trash2 size={15} aria-hidden="true" />
                                  <span>Hapus</span>
                                </button>
                              </>
                            ) : null}
                          </div>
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

      <Modal
        open={modalOpen}
        title={editing ? `Ubah Kandang ${editing.kode}` : 'Tambah Kandang Baru'}
        onClose={() => setModalOpen(false)}
      >
        <ErrorAlert message={formError} />
        <form onSubmit={(e) => void handleSave(e)} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <div className="form-grid">
            <div className="field">
              <label htmlFor="kd-kode">Kode Kandang</label>
              <input
                id="kd-kode"
                className="input mono"
                value={form.kode}
                onChange={(e) => setForm({ ...form, kode: e.target.value })}
                aria-invalid={Boolean(fieldErrors.kode)}
                required
              />
              {fieldErrors.kode ? <span className="field-error">{fieldErrors.kode}</span> : null}
            </div>
            <div className="field">
              <label htmlFor="kd-zona">Zona</label>
              <input
                id="kd-zona"
                className="input"
                value={form.zona}
                onChange={(e) => setForm({ ...form, zona: e.target.value })}
                aria-invalid={Boolean(fieldErrors.zona)}
                required
              />
              {fieldErrors.zona ? <span className="field-error">{fieldErrors.zona}</span> : null}
            </div>
          </div>

          <div className="form-grid">
            <div className="field">
              <label htmlFor="kd-spesies">Spesies Peruntukan</label>
              <select
                id="kd-spesies"
                className="select"
                value={form.idSpesies}
                onChange={(e) => setForm({ ...form, idSpesies: Number(e.target.value) })}
                required
              >
                {spesiesList.map((sp) => (
                  <option key={sp.id} value={sp.id}>
                    {sp.namaSpesies}
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label htmlFor="kd-tipe">Tipe Kandang</label>
              <select
                id="kd-tipe"
                className="select"
                value={form.tipe}
                onChange={(e) => setForm({ ...form, tipe: e.target.value as TipeKandang })}
              >
                <option value="REGULER">REGULER</option>
                <option value="KARANTINA">KARANTINA</option>
              </select>
            </div>
          </div>

          <div className="field">
            <label htmlFor="kd-kap">Kapasitas Maksimum</label>
            <input
              id="kd-kap"
              className="input mono"
              type="number"
              min={1}
              value={form.kapasitasMaks}
              onChange={(e) => setForm({ ...form, kapasitasMaks: Number(e.target.value) })}
              required
            />
          </div>

          <div className="modal-foot" style={{ padding: 0, borderTop: 0 }}>
            <button type="button" className="btn" onClick={() => setModalOpen(false)}>
              Batal
            </button>
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? 'Menyimpan...' : 'Simpan Kandang'}
            </button>
          </div>
        </form>
      </Modal>

      <Modal
        open={Boolean(cleanTarget)}
        title={cleanTarget ? `Catat Kebersihan ${cleanTarget.kode}` : 'Catat Kebersihan'}
        onClose={() => setCleanTarget(null)}
      >
        <form onSubmit={(e) => void handleCleanSubmit(e)} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <div className="field">
            <label htmlFor="kd-kondisi">Kondisi Kebersihan</label>
            <select
              id="kd-kondisi"
              className="select"
              value={kondisi}
              onChange={(e) => setKondisi(e.target.value as KondisiKebersihan)}
            >
              <option value="BERSIH">BERSIH</option>
              <option value="KOTOR">KOTOR</option>
            </select>
          </div>
          <div className="modal-foot" style={{ padding: 0, borderTop: 0 }}>
            <button type="button" className="btn" onClick={() => setCleanTarget(null)}>
              Batal
            </button>
            <button type="submit" className="btn btn-primary" disabled={cleanSaving}>
              {cleanSaving ? 'Menyimpan...' : 'Simpan Kondisi'}
            </button>
          </div>
        </form>
      </Modal>
    </section>
  );
}
