import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, buildQuery, messageOf } from '../api/client';
import { useAuth } from '../auth/AuthContext';
import { hasRole, ROLE_LABEL } from '../auth/rbac';
import { EmptyState, ErrorAlert, LoadingState } from '../components/Feedback';
import { PageHeader } from '../components/PageHeader';
import { StatusBadge } from '../components/StatusBadge';
import type { ItemGudangRes, JadwalRes, LaporanRes, PingResponse, TugasMakanRes } from '../types';
import { formatRupiah, todayIso } from '../utils/format';

type PingState = { kind: 'loading' } | { kind: 'ok'; service: string } | { kind: 'error'; message: string };

export default function Home() {
  const { user } = useAuth();
  const [ping, setPing] = useState<PingState>({ kind: 'loading' });
  const [lowStock, setLowStock] = useState<ItemGudangRes[]>([]);
  const [tugasHariIni, setTugasHariIni] = useState<TugasMakanRes[]>([]);
  const [jadwalSaya, setJadwalSaya] = useState<JadwalRes[]>([]);
  const [laporan, setLaporan] = useState<LaporanRes | null>(null);
  const [dashLoading, setDashLoading] = useState(true);
  const [dashError, setDashError] = useState<string | null>(null);

  const today = todayIso();

  useEffect(() => {
    let active = true;
    api
      .get<PingResponse>('/api/ping')
      .then((res) => {
        if (active) setPing({ kind: 'ok', service: res.service });
      })
      .catch((err: unknown) => {
        if (active) setPing({ kind: 'error', message: messageOf(err) });
      });
    return () => {
      active = false;
    };
  }, []);

  useEffect(() => {
    if (!user) return;
    let active = true;

    const tasks: Promise<void>[] = [];

    tasks.push(
      api.get<ItemGudangRes[]>('/api/item-gudang/menipis').then((items) => {
        if (active) setLowStock(items);
      }),
    );

    if (hasRole(user, 'ZOOKEEPER')) {
      tasks.push(
        api.get<TugasMakanRes[]>(`/api/tugas-makan${buildQuery({ tanggal: today })}`).then((rows) => {
          if (active) setTugasHariIni(rows);
        }),
      );
    }

    if (hasRole(user, 'ZOOKEEPER', 'DOKTER_HEWAN')) {
      tasks.push(
        api.get<JadwalRes[]>('/api/jadwal-jaga/saya').then((rows) => {
          if (active) setJadwalSaya(rows);
        }),
      );
    }

    if (hasRole(user, 'ADMIN')) {
      tasks.push(
        api.get<LaporanRes>(`/api/laporan${buildQuery({ dari: today, sampai: today })}`).then((rep) => {
          if (active) setLaporan(rep);
        }),
      );
    }

    Promise.all(tasks)
      .catch((err: unknown) => {
        if (active) setDashError(messageOf(err));
      })
      .finally(() => {
        if (active) setDashLoading(false);
      });

    return () => {
      active = false;
    };
  }, [user, today]);

  const tugasSelesai = tugasHariIni.filter((t) => t.status === 'SELESAI').length;

  return (
    <section className="page">
      <PageHeader
        title={`Halo, ${user?.nama ?? 'Petugas'}`}
        description={`Peran aktif: ${user ? ROLE_LABEL[user.role] : '-'}. Ringkasan operasional kebun binatang untuk tanggal ${today}.`}
      />

      <div className="panel">
        <div className="panel-head">
          <h2>Status Koneksi Backend</h2>
          {ping.kind === 'ok' ? <StatusBadge value="AKTIF" label={`Terhubung: ${ping.service}`} /> : null}
        </div>
        {ping.kind === 'loading' ? <p className="muted">Memeriksa koneksi ke server...</p> : null}
        {ping.kind === 'ok' ? (
          <p className="muted">
            Layanan <code>{ping.service}</code> merespons normal dan siap memproses data.
          </p>
        ) : null}
        {ping.kind === 'error' ? <ErrorAlert message={ping.message} /> : null}
      </div>

      {dashError ? <ErrorAlert message={dashError} /> : null}
      {dashLoading ? <LoadingState label="Memuat ringkasan operasional..." /> : null}

      {!dashLoading && laporan ? (
        <div className="ledger-strip" aria-label="Ringkasan admin hari ini">
          <div className="ledger-cell">
            <span className="ledger-label">Hewan Aktif</span>
            <span className="ledger-value">{laporan.hewanAktif}</span>
          </div>
          <div className="ledger-cell">
            <span className="ledger-label">Jumlah Kandang</span>
            <span className="ledger-value">{laporan.jumlahKandang}</span>
          </div>
          <div className="ledger-cell">
            <span className="ledger-label">Pengunjung Hari Ini</span>
            <span className="ledger-value">{laporan.totalPengunjung}</span>
          </div>
          <div className="ledger-cell">
            <span className="ledger-label">Pendapatan Hari Ini</span>
            <span className="ledger-value">{formatRupiah(laporan.totalPendapatan)}</span>
          </div>
        </div>
      ) : null}

      {!dashLoading && hasRole(user, 'ZOOKEEPER') ? (
        <div className="panel">
          <div className="panel-head">
            <h2>Tugas Pemberian Pakan Hari Ini</h2>
            <Link to="/pakan" className="btn btn-sm">
              Buka Modul Pakan
            </Link>
          </div>
          {tugasHariIni.length === 0 ? (
            <EmptyState
              title="Belum ada tugas pakan untuk hari ini"
              description="Koordinator atau zookeeper dapat menekan Generate Tugas di modul Pakan."
            />
          ) : (
            <p className="muted">
              Selesai <strong className="mono">{tugasSelesai}</strong> dari{' '}
              <strong className="mono">{tugasHariIni.length}</strong> tugas pemberian pakan hari ini.
            </p>
          )}
        </div>
      ) : null}

      {!dashLoading && hasRole(user, 'ZOOKEEPER', 'DOKTER_HEWAN') ? (
        <div className="panel">
          <div className="panel-head">
            <h2>Jadwal Jaga Saya</h2>
            <Link to="/jadwal" className="btn btn-sm">
              Lihat Semua Jadwal
            </Link>
          </div>
          {jadwalSaya.length === 0 ? (
            <EmptyState title="Belum ada jadwal jaga terdaftar" />
          ) : (
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Tanggal</th>
                    <th>Shift</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {jadwalSaya.slice(0, 5).map((j) => (
                    <tr key={j.id}>
                      <td className="mono">{j.tanggal}</td>
                      <td>{j.shift}</td>
                      <td>
                        <StatusBadge value={j.dibebaskan ? 'DIBATALKAN' : 'AKTIF'} label={j.dibebaskan ? 'Dibebaskan' : 'Aktif'} />
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      ) : null}

      {!dashLoading ? (
        <div className="panel">
          <div className="panel-head">
            <h2>Peringatan Stok Gudang Menipis</h2>
            <Link to="/gudang" className="btn btn-sm">
              Kelola Gudang
            </Link>
          </div>
          {lowStock.length === 0 ? (
            <EmptyState title="Seluruh stok gudang berada di atas ambang minimum" />
          ) : (
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Nama Barang</th>
                    <th>Jenis</th>
                    <th>Stok Saat Ini</th>
                    <th>Ambang Minimum</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {lowStock.map((item) => (
                    <tr key={item.id}>
                      <td>{item.namaItem}</td>
                      <td>
                        <StatusBadge value={item.jenis} />
                      </td>
                      <td className="mono">
                        {item.jumlahStok} {item.satuan}
                      </td>
                      <td className="mono">
                        {item.ambangMinimum} {item.satuan}
                      </td>
                      <td>
                        <StatusBadge value="MENIPIS" label="Menipis" />
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      ) : null}
    </section>
  );
}
