import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { ArrowRightLeft, ClipboardList, HeartPulse, Pencil, Plus, Trash2 } from 'lucide-react';
import { api, fieldErrorsOf, messageOf } from '../api/client';
import { useAuth } from '../auth/AuthContext';
import { hasRole } from '../auth/rbac';
import { EmptyState, ErrorAlert, LoadingState, SuccessAlert } from '../components/Feedback';
import { Modal } from '../components/Modal';
import { PageHeader } from '../components/PageHeader';
import { StatusBadge } from '../components/StatusBadge';
import type {
  HewanRes,
  KandangRes,
  KondisiRes,
  PindahRes,
  SpesiesRes,
  StatusKesehatan,
} from '../types';
import { formatDateTime, todayIso } from '../utils/format';

export default function HewanPage() {
  const { user } = useAuth();
  const isZookeeper = hasRole(user, 'ZOOKEEPER');
  const isDokter = hasRole(user, 'DOKTER_HEWAN');

  const [rows, setRows] = useState<HewanRes[]>([]);
  const [spesiesList, setSpesiesList] = useState<SpesiesRes[]>([]);
  const [kandangList, setKandangList] = useState<KandangRes[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  const [search, setSearch] = useState('');
  const [filterStatus, setFilterStatus] = useState('');

  // Create / Edit modal
  const [formOpen, setFormOpen] = useState(false);
  const [editing, setEditing] = useState<HewanRes | null>(null);
  const [namaHewan, setNamaHewan] = useState('');
  const [umur, setUmur] = useState(1);
  const [idSpesies, setIdSpesies] = useState(0);
  const [idKandang, setIdKandang] = useState(0);
  const [formError, setFormError] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [saving, setSaving] = useState(false);

  // Detail modal (pindah, kondisi, status kesehatan)
  const [detailHewan, setDetailHewan] = useState<HewanRes | null>(null);
  const [riwayatPindah, setRiwayatPindah] = useState<PindahRes[]>([]);
  const [riwayatKondisi, setRiwayatKondisi] = useState<KondisiRes[]>([]);
  const [detailLoading, setDetailLoading] = useState(false);
  const [detailError, setDetailError] = useState<string | null>(null);

  const [kandangTujuan, setKandangTujuan] = useState(0);
  const [alasanPindah, setAlasanPindah] = useState('');
  const [statusBaru, setStatusBaru] = useState<StatusKesehatan>('SEHAT');
  const [tanggalKondisi, setTanggalKondisi] = useState(todayIso());
  const [nafsuMakan, setNafsuMakan] = useState('Baik');
  const [perilaku, setPerilaku] = useState('Aktif');

  const load = useCallback(async () => {
    try {
      const [hewan, spesies, kandang] = await Promise.all([
        api.get<HewanRes[]>('/api/hewan'),
        api.get<SpesiesRes[]>('/api/spesies'),
        api.get<KandangRes[]>('/api/kandang'),
      ]);
      setRows(hewan);
      setSpesiesList(spesies);
      setKandangList(kandang);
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
    const firstSpesies = spesiesList[0]?.id ?? 0;
    const matchingKandang = kandangList.find((k) => k.idSpesies === firstSpesies);
    setNamaHewan('');
    setUmur(1);
    setIdSpesies(firstSpesies);
    setIdKandang(matchingKandang?.id ?? kandangList[0]?.id ?? 0);
    setFormError(null);
    setFieldErrors({});
    setFormOpen(true);
  }

  function openEdit(h: HewanRes) {
    setEditing(h);
    setNamaHewan(h.namaHewan);
    setUmur(h.umur);
    setIdSpesies(h.idSpesies);
    setIdKandang(h.idKandang);
    setFormError(null);
    setFieldErrors({});
    setFormOpen(true);
  }

  async function handleSaveHewan(e: FormEvent) {
    e.preventDefault();
    setSaving(true);
    setFormError(null);
    setFieldErrors({});
    try {
      if (editing) {
        await api.put(`/api/hewan/${editing.id}`, { namaHewan, umur });
        setNotice(`Data satwa "${namaHewan}" diperbarui.`);
      } else {
        await api.post('/api/hewan', { idSpesies, idKandang, namaHewan, umur });
        setNotice(`Satwa "${namaHewan}" ditambahkan.`);
      }
      setFormOpen(false);
      await load();
    } catch (err) {
      setFormError(messageOf(err));
      setFieldErrors(fieldErrorsOf(err));
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete(h: HewanRes) {
    if (!window.confirm(`Nonaktifkan atau hapus data satwa "${h.namaHewan}"?`)) return;
    setError(null);
    try {
      await api.remove(`/api/hewan/${h.id}`);
      setNotice(`Satwa "${h.namaHewan}" dihapus.`);
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function openDetail(h: HewanRes) {
    setDetailHewan(h);
    setDetailLoading(true);
    setDetailError(null);
    setStatusBaru(h.statusKesehatan);
    const kandidat = kandangList.filter((k) =>
      k.id !== h.idKandang &&
      k.idSpesies === h.idSpesies &&
      (isZookeeper || (isDokter && k.tipe === 'KARANTINA')),
    );
    setKandangTujuan(kandidat[0]?.id ?? 0);
    setAlasanPindah('');

    try {
      const [pindah, kondisi] = await Promise.all([
        api.get<PindahRes[]>(`/api/hewan/${h.id}/riwayat-pindah`),
        api.get<KondisiRes[]>(`/api/hewan/${h.id}/kondisi`),
      ]);
      setRiwayatPindah(pindah);
      setRiwayatKondisi(kondisi);
    } catch (err) {
      setDetailError(messageOf(err));
    } finally {
      setDetailLoading(false);
    }
  }

  async function handlePindah(e: FormEvent) {
    e.preventDefault();
    if (!detailHewan || !kandangTujuan) return;
    setDetailError(null);
    try {
      await api.post(`/api/hewan/${detailHewan.id}/pindah`, {
        idKandangTujuan: kandangTujuan,
        alasan: alasanPindah,
      });
      setNotice(`Satwa "${detailHewan.namaHewan}" berhasil dipindahkan.`);
      setDetailHewan(null);
      await load();
    } catch (err) {
      setDetailError(messageOf(err));
    }
  }

  async function handleStatusUpdate(e: FormEvent) {
    e.preventDefault();
    if (!detailHewan) return;
    setDetailError(null);
    try {
      await api.put(`/api/hewan/${detailHewan.id}/status`, { status: statusBaru });
      setNotice(`Status kesehatan "${detailHewan.namaHewan}" diubah ke ${statusBaru}.`);
      setDetailHewan(null);
      await load();
    } catch (err) {
      setDetailError(messageOf(err));
    }
  }

  async function handleTambahKondisi(e: FormEvent) {
    e.preventDefault();
    if (!detailHewan) return;
    setDetailError(null);
    try {
      await api.post(`/api/hewan/${detailHewan.id}/kondisi`, {
        tanggal: tanggalKondisi,
        nafsuMakan,
        perilaku,
      });
      const updated = await api.get<KondisiRes[]>(`/api/hewan/${detailHewan.id}/kondisi`);
      setRiwayatKondisi(updated);
      setNotice(`Kondisi harian "${detailHewan.namaHewan}" dicatat.`);
    } catch (err) {
      setDetailError(messageOf(err));
    }
  }

  const q = search.trim().toLowerCase();
  const filtered = rows.filter((h) => {
    if (filterStatus && h.statusKesehatan !== filterStatus) return false;
    if (
      q &&
      !h.namaHewan.toLowerCase().includes(q) &&
      !h.namaSpesies.toLowerCase().includes(q) &&
      !h.kodeKandang.toLowerCase().includes(q)
    ) {
      return false;
    }
    return true;
  });

  const kandangFormOptions = kandangList.filter((k) => k.idSpesies === idSpesies);
  const kandangPindahOptions = detailHewan
    ? kandangList.filter(
        (k) =>
          k.id !== detailHewan.idKandang &&
          k.idSpesies === detailHewan.idSpesies &&
          (isZookeeper || (isDokter && k.tipe === 'KARANTINA')),
      )
    : [];

  return (
    <section className="page">
      <PageHeader
        title="Data Satwa"
        description="Daftar satwa aktif, lokasi kandang, status kesehatan, dan riwayat perpindahan."
        actions={
          isZookeeper ? (
            <button
              type="button"
              className="btn btn-primary"
              onClick={openCreate}
              disabled={spesiesList.length === 0 || kandangList.length === 0}
            >
              <Plus size={18} aria-hidden="true" />
              <span>Tambah Satwa</span>
            </button>
          ) : null
        }
      />

      <ErrorAlert message={error} />
      <SuccessAlert message={notice} />

      <div className="panel">
        <div className="toolbar">
          <div className="toolbar-group grow">
            <label htmlFor="hewan-search">Cari nama satwa, spesies, atau kode kandang</label>
            <input
              id="hewan-search"
              className="input"
              type="search"
              placeholder="Ketik nama satwa, spesies, atau kode kandang..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>
          <div className="toolbar-group">
            <label htmlFor="hewan-status-filter">Status Kesehatan</label>
            <select
              id="hewan-status-filter"
              className="select"
              value={filterStatus}
              onChange={(e) => setFilterStatus(e.target.value)}
            >
              <option value="">Semua Status</option>
              <option value="SEHAT">SEHAT</option>
              <option value="SAKIT">SAKIT</option>
              <option value="MENULAR">MENULAR</option>
              <option value="PEMULIHAN">PEMULIHAN</option>
            </select>
          </div>
        </div>

        {loading ? (
          <LoadingState />
        ) : filtered.length === 0 ? (
          <EmptyState title="Tidak ada satwa ditemukan" />
        ) : (
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Nama Satwa</th>
                  <th>Spesies</th>
                  <th>Kandang</th>
                  <th>Umur</th>
                  <th>Status Kesehatan</th>
                  <th>Aksi</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((h) => (
                  <tr key={h.id}>
                    <td>
                      <strong>{h.namaHewan}</strong>
                    </td>
                    <td>{h.namaSpesies}</td>
                    <td className="mono">{h.kodeKandang}</td>
                    <td className="mono">{h.umur} th</td>
                    <td>
                      <StatusBadge value={h.statusKesehatan} />
                    </td>
                    <td>
                      <div className="row-actions">
                        <button type="button" className="btn btn-sm" onClick={() => void openDetail(h)}>
                          <ClipboardList size={15} aria-hidden="true" />
                          <span>Detail</span>
                        </button>
                        {isZookeeper ? (
                          <>
                            <button type="button" className="btn btn-sm" onClick={() => openEdit(h)}>
                              <Pencil size={15} aria-hidden="true" />
                              <span>Ubah</span>
                            </button>
                            <button
                              type="button"
                              className="btn btn-sm btn-danger"
                              onClick={() => void handleDelete(h)}
                            >
                              <Trash2 size={15} aria-hidden="true" />
                              <span>Hapus</span>
                            </button>
                          </>
                        ) : null}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <Modal
        open={formOpen}
        title={editing ? `Ubah Satwa: ${editing.namaHewan}` : 'Tambah Satwa Baru'}
        onClose={() => setFormOpen(false)}
      >
        <ErrorAlert message={formError} />
        <form onSubmit={(e) => void handleSaveHewan(e)} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          {!editing ? (
            <div className="form-grid">
              <div className="field">
                <label htmlFor="hw-spesies">Spesies</label>
                <select
                  id="hw-spesies"
                  className="select"
                  value={idSpesies}
                  onChange={(e) => {
                    const nextSp = Number(e.target.value);
                    setIdSpesies(nextSp);
                    const match = kandangList.find((k) => k.idSpesies === nextSp);
                    setIdKandang(match?.id ?? 0);
                  }}
                >
                  {spesiesList.map((s) => (
                    <option key={s.id} value={s.id}>
                      {s.namaSpesies}
                    </option>
                  ))}
                </select>
              </div>
              <div className="field">
                <label htmlFor="hw-kandang">Kandang</label>
                <select
                  id="hw-kandang"
                  className="select"
                  value={idKandang}
                  onChange={(e) => setIdKandang(Number(e.target.value))}
                  required
                >
                  {kandangFormOptions.length === 0 ? (
                    <option value="">Tidak ada kandang untuk spesies ini</option>
                  ) : (
                    kandangFormOptions.map((k) => (
                      <option key={k.id} value={k.id}>
                        {k.kode} (sisa {k.sisaKapasitas})
                      </option>
                    ))
                  )}
                </select>
              </div>
            </div>
          ) : null}

          <div className="form-grid">
            <div className="field">
              <label htmlFor="hw-nama">Nama Satwa</label>
              <input
                id="hw-nama"
                className="input"
                value={namaHewan}
                onChange={(e) => setNamaHewan(e.target.value)}
                aria-invalid={Boolean(fieldErrors.namaHewan)}
                required
              />
              {fieldErrors.namaHewan ? <span className="field-error">{fieldErrors.namaHewan}</span> : null}
            </div>
            <div className="field">
              <label htmlFor="hw-umur">Umur (tahun)</label>
              <input
                id="hw-umur"
                className="input mono"
                type="number"
                min={0}
                value={umur}
                onChange={(e) => setUmur(Number(e.target.value))}
                required
              />
            </div>
          </div>

          <div className="modal-foot" style={{ padding: 0, borderTop: 0 }}>
            <button type="button" className="btn" onClick={() => setFormOpen(false)}>
              Batal
            </button>
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? 'Menyimpan...' : 'Simpan Satwa'}
            </button>
          </div>
        </form>
      </Modal>

      <Modal
        open={Boolean(detailHewan)}
        title={detailHewan ? `Detail Satwa: ${detailHewan.namaHewan}` : 'Detail Satwa'}
        onClose={() => setDetailHewan(null)}
      >
        {detailHewan ? (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
            <ErrorAlert message={detailError} />
            <div style={{ display: 'flex', gap: '1rem', flexWrap: 'wrap', alignItems: 'center' }}>
              <span>
                Spesies: <strong>{detailHewan.namaSpesies}</strong>
              </span>
              <span>
                Kandang: <strong className="mono">{detailHewan.kodeKandang}</strong>
              </span>
              <StatusBadge value={detailHewan.statusKesehatan} />
            </div>

            {isDokter ? (
              <form
                onSubmit={(e) => void handleStatusUpdate(e)}
                style={{ borderTop: '1px solid var(--line)', paddingTop: '1rem', display: 'flex', gap: '0.75rem', alignItems: 'flex-end', flexWrap: 'wrap' }}
              >
                <div className="field" style={{ flex: 1, minWidth: 180 }}>
                  <label htmlFor="det-status">Ubah Status Kesehatan (Dokter)</label>
                  <select
                    id="det-status"
                    className="select"
                    value={statusBaru}
                    onChange={(e) => setStatusBaru(e.target.value as StatusKesehatan)}
                  >
                    <option value="SEHAT">SEHAT</option>
                    <option value="SAKIT">SAKIT</option>
                    <option value="MENULAR">MENULAR</option>
                    <option value="PEMULIHAN">PEMULIHAN</option>
                  </select>
                </div>
                <button type="submit" className="btn btn-primary">
                  <HeartPulse size={16} aria-hidden="true" />
                  <span>Perbarui Status</span>
                </button>
              </form>
            ) : null}

            {(isZookeeper || isDokter) && kandangPindahOptions.length > 0 ? (
              <form
                onSubmit={(e) => void handlePindah(e)}
                style={{ borderTop: '1px solid var(--line)', paddingTop: '1rem', display: 'flex', flexDirection: 'column', gap: '0.75rem' }}
              >
                <h3>
                  <ArrowRightLeft size={16} aria-hidden="true" style={{ verticalAlign: 'text-bottom', marginRight: 6 }} />
                  Pindah Kandang {isDokter && !isZookeeper ? '(Khusus Karantina)' : ''}
                </h3>
                <div className="form-grid">
                  <div className="field">
                    <label htmlFor="det-kandang">Kandang Tujuan</label>
                    <select
                      id="det-kandang"
                      className="select"
                      value={kandangTujuan}
                      onChange={(e) => setKandangTujuan(Number(e.target.value))}
                    >
                      {kandangPindahOptions.map((k) => (
                        <option key={k.id} value={k.id}>
                          {k.kode} ({k.tipe}, sisa {k.sisaKapasitas})
                        </option>
                      ))}
                    </select>
                  </div>
                  <div className="field">
                    <label htmlFor="det-alasan">Alasan</label>
                    <input
                      id="det-alasan"
                      className="input"
                      value={alasanPindah}
                      onChange={(e) => setAlasanPindah(e.target.value)}
                      placeholder="Contoh: Pemindahan rutin atau karantina"
                    />
                  </div>
                </div>
                <div>
                  <button type="submit" className="btn">
                    Pindahkan Satwa
                  </button>
                </div>
              </form>
            ) : null}

            <form
              onSubmit={(e) => void handleTambahKondisi(e)}
              style={{ borderTop: '1px solid var(--line)', paddingTop: '1rem', display: 'flex', flexDirection: 'column', gap: '0.75rem' }}
            >
              <h3>Catat Kondisi Harian</h3>
              <div className="form-grid">
                <div className="field">
                  <label htmlFor="kd-tgl">Tanggal</label>
                  <input
                    id="kd-tgl"
                    className="input mono"
                    type="date"
                    value={tanggalKondisi}
                    onChange={(e) => setTanggalKondisi(e.target.value)}
                    required
                  />
                </div>
                <div className="field">
                  <label htmlFor="kd-makan">Nafsu Makan</label>
                  <input
                    id="kd-makan"
                    className="input"
                    value={nafsuMakan}
                    onChange={(e) => setNafsuMakan(e.target.value)}
                    required
                  />
                </div>
              </div>
              <div className="field">
                <label htmlFor="kd-perilaku">Perilaku</label>
                <input
                  id="kd-perilaku"
                  className="input"
                  value={perilaku}
                  onChange={(e) => setPerilaku(e.target.value)}
                  required
                />
              </div>
              <div>
                <button type="submit" className="btn btn-primary">
                  Simpan Kondisi Harian
                </button>
              </div>
            </form>

            {detailLoading ? (
              <LoadingState label="Memuat riwayat..." />
            ) : (
              <div style={{ borderTop: '1px solid var(--line)', paddingTop: '1rem', display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
                <h3>Riwayat Kondisi ({riwayatKondisi.length})</h3>
                {riwayatKondisi.length === 0 ? (
                  <p className="muted">Belum ada catatan kondisi harian.</p>
                ) : (
                  <ul style={{ margin: 0, paddingLeft: '1.2rem' }}>
                    {riwayatKondisi.slice(0, 5).map((k) => (
                      <li key={k.id}>
                        <span className="mono">{k.tanggal}</span>: Nafsu makan {k.nafsuMakan}, perilaku {k.perilaku} (oleh{' '}
                        {k.namaStaff})
                      </li>
                    ))}
                  </ul>
                )}

                <h3>Riwayat Pindah Kandang ({riwayatPindah.length})</h3>
                {riwayatPindah.length === 0 ? (
                  <p className="muted">Belum ada riwayat pindah kandang.</p>
                ) : (
                  <ul style={{ margin: 0, paddingLeft: '1.2rem' }}>
                    {riwayatPindah.slice(0, 5).map((p) => (
                      <li key={p.id}>
                        <span className="mono">{p.kandangAsal}</span> ke <span className="mono">{p.kandangTujuan}</span> (
                        {formatDateTime(p.waktu)}, oleh {p.namaStaff})
                        {p.alasan ? `: ${p.alasan}` : ''}
                      </li>
                    ))}
                  </ul>
                )}
              </div>
            )}
          </div>
        ) : null}
      </Modal>
    </section>
  );
}
