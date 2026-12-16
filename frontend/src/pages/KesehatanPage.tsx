import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Plus, Trash2, XCircle } from 'lucide-react';
import { api, messageOf } from '../api/client';
import { useAuth } from '../auth/AuthContext';
import { hasRole } from '../auth/rbac';
import { EmptyState, ErrorAlert, LoadingState, SuccessAlert } from '../components/Feedback';
import { Modal } from '../components/Modal';
import { PageHeader } from '../components/PageHeader';
import { StatusBadge } from '../components/StatusBadge';
import { Tabs } from '../components/Tabs';
import type {
  HewanRes,
  ItemGudangRes,
  JadwalPeriksaRes,
  JenisPemeriksaan,
  RekamMedisRes,
  StatusKesehatan,
} from '../types';
import { todayIso } from '../utils/format';

type KesTab = 'jadwal' | 'rekam';

interface ObatDraft {
  idItem: number;
  dosis: string;
  jumlah: number;
}

export default function KesehatanPage() {
  const { user } = useAuth();
  const isDokter = hasRole(user, 'DOKTER_HEWAN');

  const [tab, setTab] = useState<KesTab>('jadwal');
  const [jadwal, setJadwal] = useState<JadwalPeriksaRes[]>([]);
  const [rekam, setRekam] = useState<RekamMedisRes[]>([]);
  const [hewanList, setHewanList] = useState<HewanRes[]>([]);
  const [obatList, setObatList] = useState<ItemGudangRes[]>([]);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);
  const [karantinaAlert, setKarantinaAlert] = useState<string | null>(null);

  // Jadwal modal
  const [jadwalOpen, setJadwalOpen] = useState(false);
  const [jHewan, setJHewan] = useState(0);
  const [jTanggal, setJTanggal] = useState(todayIso());
  const [jJenis, setJJenis] = useState<JenisPemeriksaan>('PERIKSA');

  // Rekam Medis modal
  const [rekamOpen, setRekamOpen] = useState(false);
  const [rHewan, setRHewan] = useState(0);
  const [rJadwal, setRJadwal] = useState<string>('');
  const [rJenis, setRJenis] = useState<JenisPemeriksaan>('PERIKSA');
  const [rDiagnosis, setRDiagnosis] = useState('');
  const [rTindakan, setRTindakan] = useState('');
  const [rVaksin, setRVaksin] = useState('');
  const [rStatusBaru, setRStatusBaru] = useState<string>('');
  const [rObat, setRObat] = useState<ObatDraft[]>([]);

  const load = useCallback(async () => {
    try {
      const [jRes, rRes, hRes, itemRes] = await Promise.all([
        api.get<JadwalPeriksaRes[]>('/api/jadwal-periksa'),
        api.get<RekamMedisRes[]>('/api/rekam-medis'),
        api.get<HewanRes[]>('/api/hewan'),
        api.get<ItemGudangRes[]>('/api/item-gudang'),
      ]);
      setJadwal(jRes);
      setRekam(rRes);
      setHewanList(hRes);
      setObatList(itemRes.filter((i) => i.jenis === 'OBAT'));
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

  function openNewJadwal() {
    setJHewan(hewanList[0]?.id ?? 0);
    setJTanggal(todayIso());
    setJJenis('PERIKSA');
    setJadwalOpen(true);
  }

  async function handleSaveJadwal(e: FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      await api.post('/api/jadwal-periksa', { idHewan: jHewan, tanggal: jTanggal, jenis: jJenis });
      setNotice('Jadwal pemeriksaan berhasil dibuat.');
      setJadwalOpen(false);
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function handleBatalJadwal(id: number) {
    if (!window.confirm('Batalkan jadwal pemeriksaan ini?')) return;
    setError(null);
    try {
      await api.put(`/api/jadwal-periksa/${id}/batal`);
      setNotice('Jadwal pemeriksaan dibatalkan.');
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  function openNewRekam() {
    setRHewan(hewanList[0]?.id ?? 0);
    setRJadwal('');
    setRJenis('PERIKSA');
    setRDiagnosis('');
    setRTindakan('');
    setRVaksin('');
    setRStatusBaru('');
    setRObat([]);
    setRekamOpen(true);
  }

  async function handleSaveRekam(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setKarantinaAlert(null);
    try {
      const res = await api.post<RekamMedisRes>('/api/rekam-medis', {
        idHewan: rHewan,
        idJadwal: rJadwal ? Number(rJadwal) : null,
        jenis: rJenis,
        diagnosis: rDiagnosis,
        tindakan: rTindakan,
        namaVaksin: rJenis === 'VAKSIN' ? rVaksin : null,
        statusBaru: rStatusBaru ? (rStatusBaru as StatusKesehatan) : null,
        obat: rObat,
      });
      setNotice(`Rekam medis untuk ${res.namaHewan} berhasil disimpan.`);
      if (res.sarankanKarantina) {
        setKarantinaAlert(
          `Peringatan: ${res.namaHewan} berstatus MENULAR. Segera pindahkan satwa ke kandang karantina.`,
        );
      }
      setRekamOpen(false);
      setTab('rekam');
      await load();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  return (
    <section className="page">
      <PageHeader
        title="Kesehatan & Rekam Medis"
        description="Jadwal pemeriksaan dokter hewan, tindakan klinis, vaksinasi, dan pemakaian obat."
        actions={
          isDokter ? (
            <>
              <button type="button" className="btn" onClick={openNewJadwal} disabled={hewanList.length === 0}>
                <Plus size={18} aria-hidden="true" />
                <span>Jadwal Periksa</span>
              </button>
              <button type="button" className="btn btn-primary" onClick={openNewRekam} disabled={hewanList.length === 0}>
                <Plus size={18} aria-hidden="true" />
                <span>Catat Rekam Medis</span>
              </button>
            </>
          ) : null
        }
      />

      <ErrorAlert message={error} />
      <SuccessAlert message={notice} />
      {karantinaAlert ? (
        <div role="alert" className="alert alert-warn">
          <strong>{karantinaAlert}</strong>
        </div>
      ) : null}

      <Tabs
        ariaLabel="Bagian modul kesehatan"
        active={tab}
        onChange={setTab}
        items={[
          { id: 'jadwal', label: `Jadwal Periksa (${jadwal.length})` },
          { id: 'rekam', label: `Rekam Medis (${rekam.length})` },
        ]}
      />

      <div className="panel">
        {loading ? (
          <LoadingState />
        ) : tab === 'jadwal' ? (
          jadwal.length === 0 ? (
            <EmptyState title="Belum ada jadwal pemeriksaan" />
          ) : (
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Tanggal</th>
                    <th>Satwa</th>
                    <th>Dokter Hewan</th>
                    <th>Jenis</th>
                    <th>Status</th>
                    {isDokter ? <th>Aksi</th> : null}
                  </tr>
                </thead>
                <tbody>
                  {jadwal.map((j) => (
                    <tr key={j.id}>
                      <td className="mono">{j.tanggal}</td>
                      <td>
                        <strong>{j.namaHewan}</strong>
                      </td>
                      <td>{j.namaDokter}</td>
                      <td>{j.jenis}</td>
                      <td>
                        <StatusBadge value={j.status} />
                      </td>
                      {isDokter ? (
                        <td>
                          {j.status === 'TERJADWAL' ? (
                            <button
                              type="button"
                              className="btn btn-sm btn-danger"
                              onClick={() => void handleBatalJadwal(j.id)}
                            >
                              <XCircle size={15} aria-hidden="true" />
                              <span>Batalkan</span>
                            </button>
                          ) : (
                            <span className="muted">-</span>
                          )}
                        </td>
                      ) : null}
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )
        ) : rekam.length === 0 ? (
          <EmptyState title="Belum ada rekam medis tercatat" />
        ) : (
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Tanggal</th>
                  <th>Satwa</th>
                  <th>Dokter</th>
                  <th>Jenis</th>
                  <th>Diagnosis & Tindakan</th>
                  <th>Obat</th>
                  <th>Status Hewan</th>
                </tr>
              </thead>
              <tbody>
                {rekam.map((r) => (
                  <tr key={r.id}>
                    <td className="mono">{r.tanggal}</td>
                    <td>
                      <strong>{r.namaHewan}</strong>
                    </td>
                    <td>{r.namaDokter}</td>
                    <td>
                      {r.jenis}
                      {r.namaVaksin ? ` (${r.namaVaksin})` : ''}
                    </td>
                    <td>
                      <div>{r.diagnosis}</div>
                      <div className="muted" style={{ fontSize: '0.88rem' }}>
                        Tindakan: {r.tindakan}
                      </div>
                    </td>
                    <td>
                      {r.obat.length === 0 ? (
                        <span className="muted">-</span>
                      ) : (
                        r.obat.map((o) => `${o.namaItem} (${o.dosis}, ${o.jumlah})`).join('; ')
                      )}
                    </td>
                    <td>
                      <StatusBadge value={r.statusHewan} />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <Modal open={jadwalOpen} title="Buat Jadwal Pemeriksaan" onClose={() => setJadwalOpen(false)}>
        <form onSubmit={(e) => void handleSaveJadwal(e)} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <div className="field">
            <label htmlFor="jp-hewan">Satwa</label>
            <select id="jp-hewan" className="select" value={jHewan} onChange={(e) => setJHewan(Number(e.target.value))}>
              {hewanList.map((h) => (
                <option key={h.id} value={h.id}>
                  {h.namaHewan} ({h.namaSpesies})
                </option>
              ))}
            </select>
          </div>
          <div className="form-grid">
            <div className="field">
              <label htmlFor="jp-tgl">Tanggal</label>
              <input
                id="jp-tgl"
                type="date"
                className="input mono"
                value={jTanggal}
                onChange={(e) => setJTanggal(e.target.value)}
                required
              />
            </div>
            <div className="field">
              <label htmlFor="jp-jenis">Jenis</label>
              <select
                id="jp-jenis"
                className="select"
                value={jJenis}
                onChange={(e) => setJJenis(e.target.value as JenisPemeriksaan)}
              >
                <option value="PERIKSA">PERIKSA</option>
                <option value="VAKSIN">VAKSIN</option>
              </select>
            </div>
          </div>
          <div className="modal-foot" style={{ padding: 0, borderTop: 0 }}>
            <button type="button" className="btn" onClick={() => setJadwalOpen(false)}>
              Batal
            </button>
            <button type="submit" className="btn btn-primary">
              Simpan Jadwal
            </button>
          </div>
        </form>
      </Modal>

      <Modal open={rekamOpen} title="Catat Rekam Medis" onClose={() => setRekamOpen(false)}>
        <form onSubmit={(e) => void handleSaveRekam(e)} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <div className="form-grid">
            <div className="field">
              <label htmlFor="rm-hewan">Satwa</label>
              <select id="rm-hewan" className="select" value={rHewan} onChange={(e) => setRHewan(Number(e.target.value))}>
                {hewanList.map((h) => (
                  <option key={h.id} value={h.id}>
                    {h.namaHewan} ({h.namaSpesies})
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label htmlFor="rm-jadwal">Jadwal Terkait (opsional)</label>
              <select id="rm-jadwal" className="select" value={rJadwal} onChange={(e) => setRJadwal(e.target.value)}>
                <option value="">Tanpa jadwal</option>
                {jadwal
                  .filter((j) => j.status === 'TERJADWAL')
                  .map((j) => (
                    <option key={j.id} value={j.id}>
                      #{j.id} {j.namaHewan} ({j.tanggal})
                    </option>
                  ))}
              </select>
            </div>
          </div>

          <div className="form-grid">
            <div className="field">
              <label htmlFor="rm-jenis">Jenis Pemeriksaan</label>
              <select
                id="rm-jenis"
                className="select"
                value={rJenis}
                onChange={(e) => setRJenis(e.target.value as JenisPemeriksaan)}
              >
                <option value="PERIKSA">PERIKSA</option>
                <option value="VAKSIN">VAKSIN</option>
              </select>
            </div>
            <div className="field">
              <label htmlFor="rm-status">Status Kesehatan Baru (opsional)</label>
              <select id="rm-status" className="select" value={rStatusBaru} onChange={(e) => setRStatusBaru(e.target.value)}>
                <option value="">Tidak diubah</option>
                <option value="SEHAT">SEHAT</option>
                <option value="SAKIT">SAKIT</option>
                <option value="MENULAR">MENULAR</option>
                <option value="PEMULIHAN">PEMULIHAN</option>
              </select>
            </div>
          </div>

          {rJenis === 'VAKSIN' ? (
            <div className="field">
              <label htmlFor="rm-vaksin">Nama Vaksin</label>
              <input
                id="rm-vaksin"
                className="input"
                value={rVaksin}
                onChange={(e) => setRVaksin(e.target.value)}
                required
              />
            </div>
          ) : null}

          <div className="field">
            <label htmlFor="rm-diag">Diagnosis</label>
            <textarea
              id="rm-diag"
              className="textarea"
              value={rDiagnosis}
              onChange={(e) => setRDiagnosis(e.target.value)}
              required
            />
          </div>

          <div className="field">
            <label htmlFor="rm-tindakan">Tindakan</label>
            <textarea
              id="rm-tindakan"
              className="textarea"
              value={rTindakan}
              onChange={(e) => setRTindakan(e.target.value)}
              required
            />
          </div>

          <div style={{ borderTop: '1px solid var(--line)', paddingTop: '0.75rem', display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <h3>Pemakaian Obat ({rObat.length})</h3>
              <button
                type="button"
                className="btn btn-sm"
                disabled={obatList.length === 0}
                onClick={() =>
                  setRObat((prev) => [...prev, { idItem: obatList[0]?.id ?? 0, dosis: '1x sehari', jumlah: 1 }])
                }
              >
                <Plus size={14} aria-hidden="true" />
                <span>Tambah Obat</span>
              </button>
            </div>
            {rObat.map((row, idx) => (
              <div key={idx} className="toolbar" style={{ alignItems: 'center' }}>
                <select
                  aria-label={`Obat baris ${idx + 1}`}
                  className="select"
                  style={{ flex: 2 }}
                  value={row.idItem}
                  onChange={(e) =>
                    setRObat((prev) => prev.map((o, i) => (i === idx ? { ...o, idItem: Number(e.target.value) } : o)))
                  }
                >
                  {obatList.map((ob) => (
                    <option key={ob.id} value={ob.id}>
                      {ob.namaItem} (stok {ob.jumlahStok} {ob.satuan})
                    </option>
                  ))}
                </select>
                <input
                  aria-label={`Dosis baris ${idx + 1}`}
                  className="input"
                  style={{ flex: 1 }}
                  value={row.dosis}
                  onChange={(e) =>
                    setRObat((prev) => prev.map((o, i) => (i === idx ? { ...o, dosis: e.target.value } : o)))
                  }
                  placeholder="Dosis"
                  required
                />
                <input
                  aria-label={`Jumlah baris ${idx + 1}`}
                  type="number"
                  step="0.01"
                  min="0.01"
                  className="input mono"
                  style={{ width: 96 }}
                  value={row.jumlah}
                  onChange={(e) =>
                    setRObat((prev) => prev.map((o, i) => (i === idx ? { ...o, jumlah: Number(e.target.value) } : o)))
                  }
                  required
                />
                <button
                  type="button"
                  className="btn btn-sm btn-danger"
                  aria-label={`Hapus obat baris ${idx + 1}`}
                  onClick={() => setRObat((prev) => prev.filter((_, i) => i !== idx))}
                >
                  <Trash2 size={14} aria-hidden="true" />
                </button>
              </div>
            ))}
          </div>

          <div className="modal-foot" style={{ padding: 0, borderTop: 0 }}>
            <button type="button" className="btn" onClick={() => setRekamOpen(false)}>
              Batal
            </button>
            <button type="submit" className="btn btn-primary">
              Simpan Rekam Medis
            </button>
          </div>
        </form>
      </Modal>
    </section>
  );
}
