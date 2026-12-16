import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Pencil, Plus, Trash2 } from 'lucide-react';
import { api, fieldErrorsOf, messageOf } from '../api/client';
import { useAuth } from '../auth/AuthContext';
import { hasRole } from '../auth/rbac';
import { EmptyState, ErrorAlert, LoadingState, SuccessAlert } from '../components/Feedback';
import { Modal } from '../components/Modal';
import { PageHeader } from '../components/PageHeader';
import type { SpesiesReq, SpesiesRes } from '../types';

const EMPTY_FORM: SpesiesReq = { namaSpesies: '', kategori: '', jenisPakan: '' };

export default function SpesiesPage() {
  const { user } = useAuth();
  const canManage = hasRole(user, 'ADMIN');

  const [rows, setRows] = useState<SpesiesRes[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);
  const [search, setSearch] = useState('');

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<SpesiesRes | null>(null);
  const [form, setForm] = useState<SpesiesReq>(EMPTY_FORM);
  const [formError, setFormError] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [saving, setSaving] = useState(false);

  const load = useCallback(async () => {
    try {
      const data = await api.get<SpesiesRes[]>('/api/spesies');
      setRows(data);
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
    setForm(EMPTY_FORM);
    setFormError(null);
    setFieldErrors({});
    setModalOpen(true);
  }

  function openEdit(item: SpesiesRes) {
    setEditing(item);
    setForm({ namaSpesies: item.namaSpesies, kategori: item.kategori, jenisPakan: item.jenisPakan });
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
        await api.put(`/api/spesies/${editing.id}`, form);
        setNotice(`Spesies "${form.namaSpesies}" diperbarui.`);
      } else {
        await api.post('/api/spesies', form);
        setNotice(`Spesies "${form.namaSpesies}" ditambahkan.`);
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

  async function handleDelete(item: SpesiesRes) {
    if (!window.confirm(`Hapus spesies "${item.namaSpesies}"?`)) return;
    setError(null);
    setNotice(null);
    try {
      await api.remove(`/api/spesies/${item.id}`);
      setNotice(`Spesies "${item.namaSpesies}" dihapus.`);
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  const q = search.trim().toLowerCase();
  const filtered = q
    ? rows.filter(
        (r) =>
          r.namaSpesies.toLowerCase().includes(q) ||
          r.kategori.toLowerCase().includes(q) ||
          r.jenisPakan.toLowerCase().includes(q),
      )
    : rows;

  return (
    <section className="page">
      <PageHeader
        title="Master Spesies"
        description="Daftar spesies satwa terdaftar, kategori biologis, dan jenis pakan utamanya."
        actions={
          canManage ? (
            <button type="button" className="btn btn-primary" onClick={openCreate}>
              <Plus size={18} aria-hidden="true" />
              <span>Tambah Spesies</span>
            </button>
          ) : null
        }
      />

      <ErrorAlert message={error} />
      <SuccessAlert message={notice} />

      <div className="panel">
        <div className="toolbar">
          <div className="toolbar-group grow">
            <label htmlFor="spesies-search">Cari spesies, kategori, atau jenis pakan</label>
            <input
              id="spesies-search"
              className="input"
              type="search"
              placeholder="Ketik kata kunci pencarian..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>
        </div>

        {loading ? (
          <LoadingState />
        ) : filtered.length === 0 ? (
          <EmptyState
            title="Tidak ada data spesies"
            description={q ? 'Ubah kata kunci pencarian Anda.' : 'Belum ada spesies yang dicatat.'}
          />
        ) : (
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Nama Spesies</th>
                  <th>Kategori</th>
                  <th>Jenis Pakan</th>
                  {canManage ? <th>Aksi</th> : null}
                </tr>
              </thead>
              <tbody>
                {filtered.map((item) => (
                  <tr key={item.id}>
                    <td className="mono">{item.id}</td>
                    <td>
                      <strong>{item.namaSpesies}</strong>
                    </td>
                    <td>{item.kategori}</td>
                    <td>{item.jenisPakan}</td>
                    {canManage ? (
                      <td>
                        <div className="row-actions">
                          <button type="button" className="btn btn-sm" onClick={() => openEdit(item)}>
                            <Pencil size={15} aria-hidden="true" />
                            <span>Ubah</span>
                          </button>
                          <button type="button" className="btn btn-sm btn-danger" onClick={() => void handleDelete(item)}>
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
      </div>

      <Modal
        open={modalOpen}
        title={editing ? 'Ubah Spesies' : 'Tambah Spesies'}
        onClose={() => setModalOpen(false)}
      >
        <ErrorAlert message={formError} />
        <form id="spesies-form" onSubmit={(e) => void handleSave(e)} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <div className="field">
            <label htmlFor="sp-nama">Nama Spesies</label>
            <input
              id="sp-nama"
              className="input"
              value={form.namaSpesies}
              onChange={(e) => setForm({ ...form, namaSpesies: e.target.value })}
              aria-invalid={Boolean(fieldErrors.namaSpesies)}
              required
            />
            {fieldErrors.namaSpesies ? <span className="field-error">{fieldErrors.namaSpesies}</span> : null}
          </div>
          <div className="field">
            <label htmlFor="sp-kategori">Kategori</label>
            <input
              id="sp-kategori"
              className="input"
              placeholder="Contoh: Mamalia, Aves, Reptil"
              value={form.kategori}
              onChange={(e) => setForm({ ...form, kategori: e.target.value })}
              aria-invalid={Boolean(fieldErrors.kategori)}
              required
            />
            {fieldErrors.kategori ? <span className="field-error">{fieldErrors.kategori}</span> : null}
          </div>
          <div className="field">
            <label htmlFor="sp-pakan">Jenis Pakan</label>
            <input
              id="sp-pakan"
              className="input"
              placeholder="Contoh: Karnivora, Herbivora, Omnivora"
              value={form.jenisPakan}
              onChange={(e) => setForm({ ...form, jenisPakan: e.target.value })}
              aria-invalid={Boolean(fieldErrors.jenisPakan)}
              required
            />
            {fieldErrors.jenisPakan ? <span className="field-error">{fieldErrors.jenisPakan}</span> : null}
          </div>
          <div className="modal-foot" style={{ padding: 0, borderTop: 0 }}>
            <button type="button" className="btn" onClick={() => setModalOpen(false)}>
              Batal
            </button>
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? 'Menyimpan...' : 'Simpan Spesies'}
            </button>
          </div>
        </form>
      </Modal>
    </section>
  );
}
