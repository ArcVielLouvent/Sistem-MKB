import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Check, Pencil, Plus, RefreshCw, Trash2 } from 'lucide-react';
import { api, buildQuery, messageOf } from '../api/client';
import { useAuth } from '../auth/AuthContext';
import { hasRole } from '../auth/rbac';
import { EmptyState, ErrorAlert, LoadingState, SuccessAlert } from '../components/Feedback';
import { Modal } from '../components/Modal';
import { PageHeader } from '../components/PageHeader';
import { StatusBadge } from '../components/StatusBadge';
import { Tabs } from '../components/Tabs';
import type {
  GenerateRes,
  ItemGudangRes,
  RingkasanPakanRes,
  SpesiesRes,
  TemplateMakanRes,
  TugasMakanRes,
} from '../types';
import { todayIso } from '../utils/format';

type PakanTab = 'tugas' | 'template' | 'laporan';

export default function PakanPage() {
  const { user } = useAuth();
  const isKoordinator = hasRole(user, 'KOORDINATOR_ZOOKEEPER');

  const [tab, setTab] = useState<PakanTab>('tugas');
  const [tanggal, setTanggal] = useState(todayIso());
  const [tugas, setTugas] = useState<TugasMakanRes[]>([]);
  const [templates, setTemplates] = useState<TemplateMakanRes[]>([]);
  const [ringkasan, setRingkasan] = useState<RingkasanPakanRes | null>(null);
  const [spesiesList, setSpesiesList] = useState<SpesiesRes[]>([]);
  const [pakanItems, setPakanItems] = useState<ItemGudangRes[]>([]);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  // Beri pakan modal
  const [beriTarget, setBeriTarget] = useState<TugasMakanRes | null>(null);
  const [jumlahDiberikan, setJumlahDiberikan] = useState(0);
  const [sisa, setSisa] = useState(0);

  // Template modal
  const [tplOpen, setTplOpen] = useState(false);
  const [editingTpl, setEditingTpl] = useState<TemplateMakanRes | null>(null);
  const [tplSpesies, setTplSpesies] = useState(0);
  const [tplItem, setTplItem] = useState(0);
  const [tplJam, setTplJam] = useState('08:00');
  const [tplTakaran, setTplTakaran] = useState(1);

  const loadAll = useCallback(async () => {
    try {
      const [tugasRes, tplRes, lapRes, spRes, itemRes] = await Promise.all([
        api.get<TugasMakanRes[]>(`/api/tugas-makan${buildQuery({ tanggal })}`),
        api.get<TemplateMakanRes[]>('/api/template-makan'),
        api.get<RingkasanPakanRes>(`/api/laporan-harian${buildQuery({ tanggal })}`),
        api.get<SpesiesRes[]>('/api/spesies'),
        api.get<ItemGudangRes[]>('/api/item-gudang'),
      ]);
      setTugas(tugasRes);
      setTemplates(tplRes);
      setRingkasan(lapRes);
      setSpesiesList(spRes);
      setPakanItems(itemRes.filter((i) => i.jenis === 'PAKAN'));
      setError(null);
    } catch (err) {
      setError(messageOf(err));
    } finally {
      setLoading(false);
    }
  }, [tanggal]);

  useEffect(() => {
    void Promise.resolve().then(loadAll);
  }, [loadAll]);

  async function handleGenerate() {
    setError(null);
    setNotice(null);
    try {
      const res = await api.post<GenerateRes>(`/api/tugas-makan/generate${buildQuery({ tanggal })}`);
      setNotice(`Berhasil membuat ${res.tugasBaru} tugas makan baru untuk tanggal ${res.tanggal}.`);
      await loadAll();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function handleBeri(e: FormEvent) {
    e.preventDefault();
    if (!beriTarget) return;
    setError(null);
    try {
      await api.post(`/api/tugas-makan/${beriTarget.id}/beri`, { jumlahDiberikan, sisa });
      setNotice(`Pemberian pakan untuk ${beriTarget.namaHewan} dicatat.`);
      setBeriTarget(null);
      await loadAll();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  function openCreateTpl() {
    setEditingTpl(null);
    setTplSpesies(spesiesList[0]?.id ?? 0);
    setTplItem(pakanItems[0]?.id ?? 0);
    setTplJam('08:00');
    setTplTakaran(1);
    setTplOpen(true);
  }

  function openEditTpl(t: TemplateMakanRes) {
    setEditingTpl(t);
    setTplSpesies(t.idSpesies);
    setTplItem(t.idItem);
    setTplJam(t.jamMakan.slice(0, 5));
    setTplTakaran(t.takaranPerEkor);
    setTplOpen(true);
  }

  async function handleSaveTpl(e: FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      const jamFormatted = tplJam.length === 5 ? `${tplJam}:00` : tplJam;
      if (editingTpl) {
        await api.put(`/api/template-makan/${editingTpl.id}`, {
          idItem: tplItem,
          jamMakan: jamFormatted,
          takaranPerEkor: tplTakaran,
        });
        setNotice('Template makan diperbarui.');
      } else {
        await api.post('/api/template-makan', {
          idSpesies: tplSpesies,
          idItem: tplItem,
          jamMakan: jamFormatted,
          takaranPerEkor: tplTakaran,
        });
        setNotice('Template makan ditambahkan.');
      }
      setTplOpen(false);
      await loadAll();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  async function handleDeleteTpl(t: TemplateMakanRes) {
    if (!window.confirm(`Hapus template makan ${t.namaSpesies} (${t.namaItem})?`)) return;
    setError(null);
    try {
      await api.remove(`/api/template-makan/${t.id}`);
      setNotice('Template makan dihapus.');
      await loadAll();
    } catch (err) {
      setError(messageOf(err));
    }
  }

  return (
    <section className="page">
      <PageHeader
        title="Pakan & Tugas Harian"
        description="Pengelolaan template pakan per spesies, jadwal pemberian pakan harian, dan ringkasan harian."
        actions={
          <>
            <button type="button" className="btn" onClick={() => void handleGenerate()}>
              <RefreshCw size={16} aria-hidden="true" />
              <span>Generate Tugas ({tanggal})</span>
            </button>
            {isKoordinator ? (
              <button
                type="button"
                className="btn btn-primary"
                onClick={openCreateTpl}
                disabled={spesiesList.length === 0 || pakanItems.length === 0}
              >
                <Plus size={18} aria-hidden="true" />
                <span>Tambah Template</span>
              </button>
            ) : null}
          </>
        }
      />

      <ErrorAlert message={error} />
      <SuccessAlert message={notice} />

      <Tabs
        ariaLabel="Bagian modul pakan"
        active={tab}
        onChange={setTab}
        items={[
          { id: 'tugas', label: 'Tugas Makan Harian' },
          { id: 'template', label: 'Template Makan' },
          { id: 'laporan', label: 'Laporan Harian' },
        ]}
      />

      <div className="panel">
        <div className="toolbar">
          <div className="toolbar-group">
            <label htmlFor="pakan-tanggal">Tanggal Operasional</label>
            <input
              id="pakan-tanggal"
              type="date"
              className="input mono"
              value={tanggal}
              onChange={(e) => setTanggal(e.target.value)}
            />
          </div>
        </div>

        {loading ? (
          <LoadingState />
        ) : tab === 'tugas' ? (
          tugas.length === 0 ? (
            <EmptyState
              title={`Belum ada tugas makan pada ${tanggal}`}
              description="Klik tombol Generate Tugas untuk membuat tugas dari template makan aktif."
            />
          ) : (
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Jam</th>
                    <th>Satwa</th>
                    <th>Pakan</th>
                    <th>Rencana</th>
                    <th>Diberikan</th>
                    <th>Sisa</th>
                    <th>Status</th>
                    <th>Aksi</th>
                  </tr>
                </thead>
                <tbody>
                  {tugas.map((t) => (
                    <tr key={t.id}>
                      <td className="mono">{t.jamMakan}</td>
                      <td>
                        <strong>{t.namaHewan}</strong>
                      </td>
                      <td>{t.namaItem}</td>
                      <td className="mono">{t.jumlahRencana}</td>
                      <td className="mono">{t.jumlahDiberikan ?? '-'}</td>
                      <td className="mono">{t.sisa ?? '-'}</td>
                      <td>
                        <StatusBadge value={t.status} />
                      </td>
                      <td>
                        {t.status === 'TERJADWAL' ? (
                          <button
                            type="button"
                            className="btn btn-sm btn-primary"
                            onClick={() => {
                              setBeriTarget(t);
                              setJumlahDiberikan(t.jumlahRencana);
                              setSisa(0);
                            }}
                          >
                            <Check size={15} aria-hidden="true" />
                            <span>Catat Pemberian</span>
                          </button>
                        ) : (
                          <span className="muted">Tercatat</span>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )
        ) : tab === 'template' ? (
          templates.length === 0 ? (
            <EmptyState title="Belum ada template makan" />
          ) : (
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Spesies</th>
                    <th>Item Pakan</th>
                    <th>Jam Makan</th>
                    <th>Takaran / Ekor</th>
                    {isKoordinator ? <th>Aksi</th> : null}
                  </tr>
                </thead>
                <tbody>
                  {templates.map((t) => (
                    <tr key={t.id}>
                      <td>
                        <strong>{t.namaSpesies}</strong>
                      </td>
                      <td>{t.namaItem}</td>
                      <td className="mono">{t.jamMakan}</td>
                      <td className="mono">{t.takaranPerEkor}</td>
                      {isKoordinator ? (
                        <td>
                          <div className="row-actions">
                            <button type="button" className="btn btn-sm" onClick={() => openEditTpl(t)}>
                              <Pencil size={15} aria-hidden="true" />
                              <span>Ubah</span>
                            </button>
                            <button
                              type="button"
                              className="btn btn-sm btn-danger"
                              onClick={() => void handleDeleteTpl(t)}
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
          )
        ) : ringkasan ? (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
            <div className="ledger-strip">
              <div className="ledger-cell">
                <span className="ledger-label">Total Tugas</span>
                <span className="ledger-value">{ringkasan.totalTugas}</span>
              </div>
              <div className="ledger-cell">
                <span className="ledger-label">Selesai</span>
                <span className="ledger-value">{ringkasan.selesai}</span>
              </div>
              <div className="ledger-cell">
                <span className="ledger-label">Belum Selesai</span>
                <span className="ledger-value">{ringkasan.belumSelesai}</span>
              </div>
              <div className="ledger-cell">
                <span className="ledger-label">Total Diberikan / Sisa</span>
                <span className="ledger-value">
                  {ringkasan.totalDiberikan} / {ringkasan.totalSisa}
                </span>
              </div>
            </div>
            <h3>Catatan Kondisi Hewan ({ringkasan.kondisi.length})</h3>
            {ringkasan.kondisi.length === 0 ? (
              <EmptyState title="Belum ada catatan kondisi hewan pada tanggal ini" />
            ) : (
              <div className="table-wrap">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Tanggal</th>
                      <th>Petugas</th>
                      <th>Nafsu Makan</th>
                      <th>Perilaku</th>
                    </tr>
                  </thead>
                  <tbody>
                    {ringkasan.kondisi.map((k) => (
                      <tr key={k.id}>
                        <td className="mono">{k.tanggal}</td>
                        <td>{k.namaStaff}</td>
                        <td>{k.nafsuMakan}</td>
                        <td>{k.perilaku}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        ) : null}
      </div>

      <Modal
        open={Boolean(beriTarget)}
        title={beriTarget ? `Catat Pemberian: ${beriTarget.namaHewan}` : 'Catat Pemberian Pakan'}
        onClose={() => setBeriTarget(null)}
      >
        <form onSubmit={(e) => void handleBeri(e)} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <div className="form-grid">
            <div className="field">
              <label htmlFor="beri-jumlah">Jumlah Diberikan</label>
              <input
                id="beri-jumlah"
                type="number"
                step="0.01"
                min={0}
                className="input mono"
                value={jumlahDiberikan}
                onChange={(e) => setJumlahDiberikan(Number(e.target.value))}
                required
              />
            </div>
            <div className="field">
              <label htmlFor="beri-sisa">Sisa Pakan</label>
              <input
                id="beri-sisa"
                type="number"
                step="0.01"
                min={0}
                className="input mono"
                value={sisa}
                onChange={(e) => setSisa(Number(e.target.value))}
                required
              />
            </div>
          </div>
          <div className="modal-foot" style={{ padding: 0, borderTop: 0 }}>
            <button type="button" className="btn" onClick={() => setBeriTarget(null)}>
              Batal
            </button>
            <button type="submit" className="btn btn-primary">
              Simpan Pemberian
            </button>
          </div>
        </form>
      </Modal>

      <Modal
        open={tplOpen}
        title={editingTpl ? 'Ubah Template Makan' : 'Tambah Template Makan'}
        onClose={() => setTplOpen(false)}
      >
        <form onSubmit={(e) => void handleSaveTpl(e)} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          {!editingTpl ? (
            <div className="field">
              <label htmlFor="tpl-sp">Spesies</label>
              <select
                id="tpl-sp"
                className="select"
                value={tplSpesies}
                onChange={(e) => setTplSpesies(Number(e.target.value))}
              >
                {spesiesList.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.namaSpesies}
                  </option>
                ))}
              </select>
            </div>
          ) : null}
          <div className="field">
            <label htmlFor="tpl-item">Item Pakan (Gudang)</label>
            <select id="tpl-item" className="select" value={tplItem} onChange={(e) => setTplItem(Number(e.target.value))}>
              {pakanItems.map((i) => (
                <option key={i.id} value={i.id}>
                  {i.namaItem} ({i.satuan})
                </option>
              ))}
            </select>
          </div>
          <div className="form-grid">
            <div className="field">
              <label htmlFor="tpl-jam">Jam Makan</label>
              <input
                id="tpl-jam"
                type="time"
                className="input mono"
                value={tplJam}
                onChange={(e) => setTplJam(e.target.value)}
                required
              />
            </div>
            <div className="field">
              <label htmlFor="tpl-takaran">Takaran per Ekor</label>
              <input
                id="tpl-takaran"
                type="number"
                step="0.01"
                min="0.01"
                className="input mono"
                value={tplTakaran}
                onChange={(e) => setTplTakaran(Number(e.target.value))}
                required
              />
            </div>
          </div>
          <div className="modal-foot" style={{ padding: 0, borderTop: 0 }}>
            <button type="button" className="btn" onClick={() => setTplOpen(false)}>
              Batal
            </button>
            <button type="submit" className="btn btn-primary">
              Simpan Template
            </button>
          </div>
        </form>
      </Modal>
    </section>
  );
}
