import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Pencil, Plus, Stethoscope } from 'lucide-react';
import { api, fieldErrorsOf, messageOf } from '../api/client';
import { useAuth } from '../auth/AuthContext';
import { hasRole, ROLE_LABEL } from '../auth/rbac';
import { EmptyState, ErrorAlert, LoadingState, SuccessAlert } from '../components/Feedback';
import { Modal } from '../components/Modal';
import { PageHeader } from '../components/PageHeader';
import { StatusBadge } from '../components/StatusBadge';
import type { RoleStaff, SpesiesRes, StaffResponse } from '../types';

const ROLES: RoleStaff[] = [
  'ADMIN',
  'KOORDINATOR_ZOOKEEPER',
  'ZOOKEEPER',
  'DOKTER_HEWAN',
  'STAF_GUDANG',
  'KEPALA_GUDANG',
];

export default function StaffPage() {
  const { user } = useAuth();
  const isAdmin = hasRole(user, 'ADMIN');

  const [rows, setRows] = useState<StaffResponse[]>([]);
  const [spesiesList, setSpesiesList] = useState<SpesiesRes[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);
  const [filterRole, setFilterRole] = useState('');

  // Create / Edit modal
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<StaffResponse | null>(null);
  const [nama, setNama] = useState('');
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState<RoleStaff>('ZOOKEEPER');
  const [formError, setFormError] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});

  // Spesialisasi modal
  const [spesTarget, setSpesTarget] = useState<StaffResponse | null>(null);
  const [selectedSpesies, setSelectedSpesies] = useState<number[]>([]);

  const load = useCallback(async () => {
    try {
      const [sRes, spRes] = await Promise.all([
        api.get<StaffResponse[]>('/api/staff'),
        api.get<SpesiesRes[]>('/api/spesies'),
      ]);
      setRows(sRes);
      setSpesiesList(spRes);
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
    setNama('');
    setUsername('');
    setPassword('');
    setRole('ZOOKEEPER');
    setFormError(null);
    setFieldErrors({});
    setModalOpen(true);
  }

  function openEdit(s: StaffResponse) {
    setEditing(s);
    setNama(s.nama);
    setUsername(s.username);
    setPassword('');
    setRole(s.role);
    setFormError(null);
    setFieldErrors({});
    setModalOpen(true);
  }

  async function handleSave(e: FormEvent) {
    e.preventDefault();
    setFormError(null);
    setFieldErrors({});
    try {
      if (editing) {
        await api.put(`/api/staff/${editing.id}`, {
          nama,
          password: password || undefined,
          role,
        });
        setNotice(`Data staf "${nama}" diperbarui.`);
      } else {
        await api.post('/api/staff', { nama, username, password, role });
        setNotice(`Staf baru "${nama}" ditambahkan.`);
      }
      setModalOpen(false);
      await load();
    } catch (err) {
      setFormError(messageOf(err));
      setFieldErrors(fieldErrorsOf(err));
    }
  }

  async function toggleAktif(s: StaffResponse) {
    setError(null);
    try {
      await api.put(`/api/staff/${s.id}/aktif`, { aktif: !s.aktif });
      setNotice(`Status akun "${s.nama}" diubah menjadi ${!s.aktif ? 'Aktif' : 'Nonaktif'}.`);
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function handleSaveSpesialisasi(e: FormEvent) {
    e.preventDefault();
    if (!spesTarget) return;
    setError(null);
    try {
      await api.put(`/api/staff/${spesTarget.id}/spesialisasi`, { idSpesies: selectedSpesies });
      setNotice(`Spesialisasi dokter "${spesTarget.nama}" diperbarui.`);
      setSpesTarget(null);
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  const filtered = filterRole ? rows.filter((r) => r.role === filterRole) : rows;

  return (
    <section className="page">
      <PageHeader
        title="Manajemen Staf"
        description="Pengelolaan akun staf, peran akses, status keaktifan, dan spesialisasi dokter hewan."
        actions={
          isAdmin ? (
            <button type="button" className="btn btn-primary" onClick={openCreate}>
              <Plus size={18} aria-hidden="true" />
              <span>Tambah Staf</span>
            </button>
          ) : null
        }
      />

      <ErrorAlert message={error} />
      <SuccessAlert message={notice} />

      <div className="panel">
        <div className="toolbar">
          <div className="toolbar-group">
            <label htmlFor="staf-role-filter">Filter Peran</label>
            <select
              id="staf-role-filter"
              className="select"
              value={filterRole}
              onChange={(e) => setFilterRole(e.target.value)}
            >
              <option value="">Semua Peran</option>
              {ROLES.map((r) => (
                <option key={r} value={r}>
                  {ROLE_LABEL[r]}
                </option>
              ))}
            </select>
          </div>
        </div>

        {loading ? (
          <LoadingState />
        ) : filtered.length === 0 ? (
          <EmptyState title="Tidak ada data staf" />
        ) : (
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Nama</th>
                  <th>Username</th>
                  <th>Peran</th>
                  <th>Status</th>
                  {isAdmin ? <th>Aksi</th> : null}
                </tr>
              </thead>
              <tbody>
                {filtered.map((s) => (
                  <tr key={s.id}>
                    <td>
                      <strong>{s.nama}</strong>
                    </td>
                    <td className="mono">{s.username}</td>
                    <td>{ROLE_LABEL[s.role]}</td>
                    <td>
                      <StatusBadge value={s.aktif ? 'AKTIF' : 'NONAKTIF'} label={s.aktif ? 'Aktif' : 'Nonaktif'} />
                    </td>
                    {isAdmin ? (
                      <td>
                        <div className="row-actions">
                          <button type="button" className="btn btn-sm" onClick={() => openEdit(s)}>
                            <Pencil size={15} aria-hidden="true" />
                            <span>Ubah</span>
                          </button>
                          <button type="button" className="btn btn-sm" onClick={() => void toggleAktif(s)}>
                            {s.aktif ? 'Nonaktifkan' : 'Aktifkan'}
                          </button>
                          {s.role === 'DOKTER_HEWAN' ? (
                            <button
                              type="button"
                              className="btn btn-sm"
                              onClick={() => {
                                setSpesTarget(s);
                                setSelectedSpesies(s.spesialisasi);
                              }}
                            >
                              <Stethoscope size={15} aria-hidden="true" />
                              <span>Spesialisasi ({s.spesialisasi.length})</span>
                            </button>
                          ) : null}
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

      <Modal open={modalOpen} title={editing ? `Ubah Staf: ${editing.nama}` : 'Tambah Staf Baru'} onClose={() => setModalOpen(false)}>
        <ErrorAlert message={formError} />
        <form onSubmit={(e) => void handleSave(e)} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <div className="field">
            <label htmlFor="st-nama">Nama Lengkap</label>
            <input
              id="st-nama"
              className="input"
              value={nama}
              onChange={(e) => setNama(e.target.value)}
              aria-invalid={Boolean(fieldErrors.nama)}
              required
            />
            {fieldErrors.nama ? <span className="field-error">{fieldErrors.nama}</span> : null}
          </div>
          {!editing ? (
            <div className="field">
              <label htmlFor="st-user">Username</label>
              <input
                id="st-user"
                className="input mono"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                aria-invalid={Boolean(fieldErrors.username)}
                required
              />
              {fieldErrors.username ? <span className="field-error">{fieldErrors.username}</span> : null}
            </div>
          ) : null}
          <div className="form-grid">
            <div className="field">
              <label htmlFor="st-pass">
                Password {editing ? '(kosongkan jika tidak diubah)' : '(min 8 karakter)'}
              </label>
              <input
                id="st-pass"
                type="password"
                className="input"
                minLength={editing ? undefined : 8}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                aria-invalid={Boolean(fieldErrors.password)}
                required={!editing}
              />
              {fieldErrors.password ? <span className="field-error">{fieldErrors.password}</span> : null}
            </div>
            <div className="field">
              <label htmlFor="st-role">Peran</label>
              <select id="st-role" className="select" value={role} onChange={(e) => setRole(e.target.value as RoleStaff)}>
                {ROLES.map((r) => (
                  <option key={r} value={r}>
                    {ROLE_LABEL[r]}
                  </option>
                ))}
              </select>
            </div>
          </div>
          <div className="modal-foot" style={{ padding: 0, borderTop: 0 }}>
            <button type="button" className="btn" onClick={() => setModalOpen(false)}>
              Batal
            </button>
            <button type="submit" className="btn btn-primary">
              Simpan Staf
            </button>
          </div>
        </form>
      </Modal>

      <Modal
        open={Boolean(spesTarget)}
        title={spesTarget ? `Spesialisasi Dokter: ${spesTarget.nama}` : 'Spesialisasi Dokter'}
        onClose={() => setSpesTarget(null)}
      >
        <form onSubmit={(e) => void handleSaveSpesialisasi(e)} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <p className="muted">Pilih spesies yang dapat ditangani oleh dokter hewan ini.</p>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.25rem' }}>
            {spesiesList.map((sp) => (
              <label key={sp.id} className="checkbox-label">
                <input
                  type="checkbox"
                  checked={selectedSpesies.includes(sp.id)}
                  onChange={(e) => {
                    if (e.target.checked) {
                      setSelectedSpesies((prev) => [...prev, sp.id]);
                    } else {
                      setSelectedSpesies((prev) => prev.filter((id) => id !== sp.id));
                    }
                  }}
                />
                <span>
                  {sp.namaSpesies} ({sp.kategori})
                </span>
              </label>
            ))}
          </div>
          <div className="modal-foot" style={{ padding: 0, borderTop: 0 }}>
            <button type="button" className="btn" onClick={() => setSpesTarget(null)}>
              Batal
            </button>
            <button type="submit" className="btn btn-primary">
              Simpan Spesialisasi
            </button>
          </div>
        </form>
      </Modal>
    </section>
  );
}
