import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Plus, Trash2 } from 'lucide-react';
import { api, messageOf } from '../api/client';
import { useAuth } from '../auth/AuthContext';
import { hasRole, ROLE_LABEL } from '../auth/rbac';
import { EmptyState, ErrorAlert, LoadingState, SuccessAlert } from '../components/Feedback';
import { Modal } from '../components/Modal';
import { PageHeader } from '../components/PageHeader';
import { StatusBadge } from '../components/StatusBadge';
import { Tabs } from '../components/Tabs';
import type {
  JadwalRes,
  KandangRes,
  PenugasanRes,
  Shift,
  SpesiesRes,
  StaffResponse,
  TukarShiftRes,
} from '../types';
import { todayIso } from '../utils/format';

type JadwalTab = 'jadwal' | 'penugasan' | 'tukar';

export default function JadwalPage() {
  const { user } = useAuth();
  const isAdmin = hasRole(user, 'ADMIN');
  const isKoordinator = hasRole(user, 'KOORDINATOR_ZOOKEEPER');
  const isZookeeper = hasRole(user, 'ZOOKEEPER');
  const isDokter = hasRole(user, 'DOKTER_HEWAN');

  const [tab, setTab] = useState<JadwalTab>('jadwal');
  const [jadwal, setJadwal] = useState<JadwalRes[]>([]);
  const [penugasan, setPenugasan] = useState<PenugasanRes[]>([]);
  const [tukar, setTukar] = useState<TukarShiftRes[]>([]);
  const [staffList, setStaffList] = useState<StaffResponse[]>([]);
  const [spesiesList, setSpesiesList] = useState<SpesiesRes[]>([]);
  const [kandangList, setKandangList] = useState<KandangRes[]>([]);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  // Jadwal modal
  const [jOpen, setJOpen] = useState(false);
  const [jStaff, setJStaff] = useState(0);
  const [jTanggal, setJTanggal] = useState(todayIso());
  const [jShift, setJShift] = useState<Shift>('PAGI');

  // Penugasan modal
  const [pOpen, setPOpen] = useState(false);
  const [pStaff, setPStaff] = useState(0);
  const [pSpesies, setPSpesies] = useState('');
  const [pKandang, setPKandang] = useState('');

  const load = useCallback(async () => {
    try {
      const canSeeAllJadwal = isAdmin || isKoordinator;
      const [jRes, pRes, tRes] = await Promise.all([
        api.get<JadwalRes[]>(canSeeAllJadwal ? '/api/jadwal-jaga' : '/api/jadwal-jaga/saya'),
        api.get<PenugasanRes[]>(canSeeAllJadwal ? '/api/penugasan-area' : '/api/penugasan-area/saya'),
        isKoordinator || isZookeeper
          ? api.get<TukarShiftRes[]>(isKoordinator ? '/api/tukar-shift' : '/api/tukar-shift/saya')
          : Promise.resolve([]),
      ]);
      setJadwal(jRes);
      setPenugasan(pRes);
      setTukar(tRes);

      if (canSeeAllJadwal) {
        const [sRes, spRes, kRes] = await Promise.all([
          api.get<StaffResponse[]>('/api/staff'),
          api.get<SpesiesRes[]>('/api/spesies'),
          api.get<KandangRes[]>('/api/kandang'),
        ]);
        setStaffList(sRes.filter((s) => s.aktif));
        setSpesiesList(spRes);
        setKandangList(kRes);
      }
      setError(null);
    } catch (err) {
      setError(messageOf(err));
    } finally {
      setLoading(false);
    }
  }, [isAdmin, isKoordinator, isZookeeper]);

  useEffect(() => {
    void Promise.resolve().then(load);
  }, [load]);

  const assignableStaffForJadwal = staffList.filter((s) =>
    isAdmin ? s.role === 'DOKTER_HEWAN' : s.role === 'ZOOKEEPER' || s.role === 'KOORDINATOR_ZOOKEEPER',
  );
  const zookeeperStaff = staffList.filter((s) => s.role === 'ZOOKEEPER' || s.role === 'KOORDINATOR_ZOOKEEPER');

  function openNewJadwal() {
    setJStaff(assignableStaffForJadwal[0]?.id ?? 0);
    setJTanggal(todayIso());
    setJShift('PAGI');
    setJOpen(true);
  }

  async function handleSaveJadwal(e: FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      await api.post('/api/jadwal-jaga', { idStaff: jStaff, tanggal: jTanggal, shift: jShift });
      setNotice('Jadwal jaga ditambahkan.');
      setJOpen(false);
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function handleDeleteJadwal(id: number) {
    if (!window.confirm('Hapus jadwal jaga ini?')) return;
    setError(null);
    try {
      await api.remove(`/api/jadwal-jaga/${id}`);
      setNotice('Jadwal jaga dihapus.');
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  function openNewPenugasan() {
    setPStaff(zookeeperStaff[0]?.id ?? 0);
    setPSpesies('');
    setPKandang('');
    setPOpen(true);
  }

  async function handleSavePenugasan(e: FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      await api.post('/api/penugasan-area', {
        idStaff: pStaff,
        idSpesies: pSpesies ? Number(pSpesies) : null,
        idKandang: pKandang ? Number(pKandang) : null,
      });
      setNotice('Penugasan area ditambahkan.');
      setPOpen(false);
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function handleDeletePenugasan(id: number) {
    if (!window.confirm('Hapus penugasan area ini?')) return;
    setError(null);
    try {
      await api.remove(`/api/penugasan-area/${id}`);
      setNotice('Penugasan area dihapus.');
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function handleAjukanTukar(idJadwal: number) {
    setError(null);
    try {
      await api.post('/api/tukar-shift', { idJadwal });
      setNotice('Pengajuan tukar shift dikirim.');
      setTab('tukar');
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function handleKeputusanTukar(id: number, action: 'setuju' | 'tolak') {
    setError(null);
    try {
      await api.put(`/api/tukar-shift/${id}/${action}`);
      setNotice(`Pengajuan tukar shift #${id} ${action === 'setuju' ? 'disetujui' : 'ditolak'}.`);
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  const tabs: { id: JadwalTab; label: string }[] = [
    { id: 'jadwal', label: `Jadwal Jaga (${jadwal.length})` },
    { id: 'penugasan', label: `Penugasan Area (${penugasan.length})` },
  ];
  if (isKoordinator || isZookeeper) {
    tabs.push({ id: 'tukar', label: `Tukar Shift (${tukar.length})` });
  }

  return (
    <section className="page">
      <PageHeader
        title="Jadwal Jaga, Area & Tukar Shift"
        description="Pengaturan jadwal shift petugas, penugasan area spesies atau kandang, dan permohonan tukar shift."
        actions={
          <>
            {isAdmin || isKoordinator ? (
              <button
                type="button"
                className="btn btn-primary"
                onClick={openNewJadwal}
                disabled={assignableStaffForJadwal.length === 0}
              >
                <Plus size={18} aria-hidden="true" />
                <span>Tambah Jadwal Jaga</span>
              </button>
            ) : null}
            {isKoordinator ? (
              <button
                type="button"
                className="btn"
                onClick={openNewPenugasan}
                disabled={zookeeperStaff.length === 0}
              >
                <Plus size={18} aria-hidden="true" />
                <span>Tambah Penugasan</span>
              </button>
            ) : null}
          </>
        }
      />

      <ErrorAlert message={error} />
      <SuccessAlert message={notice} />

      <Tabs ariaLabel="Bagian modul jadwal" active={tab} onChange={setTab} items={tabs} />

      <div className="panel">
        {loading ? (
          <LoadingState />
        ) : tab === 'jadwal' ? (
          jadwal.length === 0 ? (
            <EmptyState title="Belum ada jadwal jaga" />
          ) : (
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Tanggal</th>
                    <th>Shift</th>
                    <th>Petugas</th>
                    <th>Status</th>
                    <th>Aksi</th>
                  </tr>
                </thead>
                <tbody>
                  {jadwal.map((j) => (
                    <tr key={j.id}>
                      <td className="mono">{j.tanggal}</td>
                      <td>{j.shift}</td>
                      <td>
                        <strong>{j.namaStaff}</strong>
                      </td>
                      <td>
                        <StatusBadge
                          value={j.dibebaskan ? 'DIBATALKAN' : 'AKTIF'}
                          label={j.dibebaskan ? 'Dibebaskan' : 'Aktif'}
                        />
                      </td>
                      <td>
                        <div className="row-actions">
                          {isZookeeper && j.idStaff === user?.id && !j.dibebaskan ? (
                            <button type="button" className="btn btn-sm" onClick={() => void handleAjukanTukar(j.id)}>
                              Ajukan Tukar Shift
                            </button>
                          ) : null}
                          {isAdmin || isKoordinator ? (
                            <button
                              type="button"
                              className="btn btn-sm btn-danger"
                              onClick={() => void handleDeleteJadwal(j.id)}
                            >
                              <Trash2 size={15} aria-hidden="true" />
                              <span>Hapus</span>
                            </button>
                          ) : null}
                          {isDokter && !isAdmin ? <span className="muted">-</span> : null}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )
        ) : tab === 'penugasan' ? (
          penugasan.length === 0 ? (
            <EmptyState title="Belum ada penugasan area" />
          ) : (
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Petugas</th>
                    <th>Spesies</th>
                    <th>Kandang</th>
                    {isKoordinator ? <th>Aksi</th> : null}
                  </tr>
                </thead>
                <tbody>
                  {penugasan.map((p) => (
                    <tr key={p.id}>
                      <td>
                        <strong>{p.namaStaff}</strong>
                      </td>
                      <td>{p.namaSpesies ?? '-'}</td>
                      <td className="mono">{p.kodeKandang ?? '-'}</td>
                      {isKoordinator ? (
                        <td>
                          <button
                            type="button"
                            className="btn btn-sm btn-danger"
                            onClick={() => void handleDeletePenugasan(p.id)}
                          >
                            <Trash2 size={15} aria-hidden="true" />
                            <span>Hapus</span>
                          </button>
                        </td>
                      ) : null}
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )
        ) : tukar.length === 0 ? (
          <EmptyState title="Belum ada permohonan tukar shift" />
        ) : (
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Tanggal</th>
                  <th>Shift</th>
                  <th>Pengaju</th>
                  <th>Status</th>
                  {isKoordinator ? <th>Aksi</th> : null}
                </tr>
              </thead>
              <tbody>
                {tukar.map((t) => (
                  <tr key={t.id}>
                    <td className="mono">#{t.id}</td>
                    <td className="mono">{t.tanggal}</td>
                    <td>{t.shift}</td>
                    <td>{t.namaPengaju}</td>
                    <td>
                      <StatusBadge value={t.status} />
                    </td>
                    {isKoordinator ? (
                      <td>
                        {t.status === 'DIAJUKAN' ? (
                          <div className="row-actions">
                            <button
                              type="button"
                              className="btn btn-sm btn-primary"
                              onClick={() => void handleKeputusanTukar(t.id, 'setuju')}
                            >
                              Setujui
                            </button>
                            <button
                              type="button"
                              className="btn btn-sm btn-danger"
                              onClick={() => void handleKeputusanTukar(t.id, 'tolak')}
                            >
                              Tolak
                            </button>
                          </div>
                        ) : (
                          <span className="muted">Selesai</span>
                        )}
                      </td>
                    ) : null}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <Modal open={jOpen} title="Tambah Jadwal Jaga" onClose={() => setJOpen(false)}>
        <form onSubmit={(e) => void handleSaveJadwal(e)} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <div className="field">
            <label htmlFor="jj-staff">Petugas</label>
            <select id="jj-staff" className="select" value={jStaff} onChange={(e) => setJStaff(Number(e.target.value))}>
              {assignableStaffForJadwal.map((s) => (
                <option key={s.id} value={s.id}>
                  {s.nama} ({ROLE_LABEL[s.role]})
                </option>
              ))}
            </select>
          </div>
          <div className="form-grid">
            <div className="field">
              <label htmlFor="jj-tgl">Tanggal</label>
              <input
                id="jj-tgl"
                type="date"
                className="input mono"
                value={jTanggal}
                onChange={(e) => setJTanggal(e.target.value)}
                required
              />
            </div>
            <div className="field">
              <label htmlFor="jj-shift">Shift</label>
              <select id="jj-shift" className="select" value={jShift} onChange={(e) => setJShift(e.target.value as Shift)}>
                <option value="PAGI">PAGI</option>
                <option value="SIANG">SIANG</option>
                <option value="MALAM">MALAM</option>
              </select>
            </div>
          </div>
          <div className="modal-foot" style={{ padding: 0, borderTop: 0 }}>
            <button type="button" className="btn" onClick={() => setJOpen(false)}>
              Batal
            </button>
            <button type="submit" className="btn btn-primary">
              Simpan Jadwal
            </button>
          </div>
        </form>
      </Modal>

      <Modal open={pOpen} title="Tambah Penugasan Area" onClose={() => setPOpen(false)}>
        <form onSubmit={(e) => void handleSavePenugasan(e)} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <div className="field">
            <label htmlFor="pa-staff">Zookeeper</label>
            <select id="pa-staff" className="select" value={pStaff} onChange={(e) => setPStaff(Number(e.target.value))}>
              {zookeeperStaff.map((s) => (
                <option key={s.id} value={s.id}>
                  {s.nama}
                </option>
              ))}
            </select>
          </div>
          <div className="form-grid">
            <div className="field">
              <label htmlFor="pa-spesies">Spesies (opsional)</label>
              <select id="pa-spesies" className="select" value={pSpesies} onChange={(e) => setPSpesies(e.target.value)}>
                <option value="">Tidak ditentukan</option>
                {spesiesList.map((sp) => (
                  <option key={sp.id} value={sp.id}>
                    {sp.namaSpesies}
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label htmlFor="pa-kandang">Kandang (opsional)</label>
              <select id="pa-kandang" className="select" value={pKandang} onChange={(e) => setPKandang(e.target.value)}>
                <option value="">Tidak ditentukan</option>
                {kandangList.map((k) => (
                  <option key={k.id} value={k.id}>
                    {k.kode} ({k.namaSpesies})
                  </option>
                ))}
              </select>
            </div>
          </div>
          <div className="modal-foot" style={{ padding: 0, borderTop: 0 }}>
            <button type="button" className="btn" onClick={() => setPOpen(false)}>
              Batal
            </button>
            <button type="submit" className="btn btn-primary">
              Simpan Penugasan
            </button>
          </div>
        </form>
      </Modal>
    </section>
  );
}
