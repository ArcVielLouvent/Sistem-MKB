import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { afterEach, describe, expect, it, vi } from 'vitest';
import App from './App';
import { setAuthToken } from './api/client';

afterEach(() => {
  vi.unstubAllGlobals();
  window.localStorage.clear();
  setAuthToken(null);
});

function renderAt(path: string) {
  return render(
    <MemoryRouter initialEntries={[path]}>
      <App />
    </MemoryRouter>,
  );
}

describe('App', () => {
  it('mengarahkan pengguna yang belum login ke halaman masuk', () => {
    renderAt('/');
    expect(screen.getByRole('heading', { name: /Masuk ke Panel Staf/i })).toBeInTheDocument();
  });

  it('berhasil login melalui form dan menampilkan menu Admin serta status backend', async () => {
    const adminUser = {
      id: 1,
      nama: 'Administrator',
      username: 'admin',
      role: 'ADMIN',
      aktif: true,
      hakAkses: [],
      spesialisasi: [],
    };

    const fetchMock = vi.fn().mockImplementation(async (url: string) => {
      if (url.endsWith('/api/auth/login')) {
        return { ok: true, status: 200, json: async () => ({ token: 'tok-123', user: adminUser }) };
      }
      if (url.endsWith('/api/auth/me')) {
        return { ok: true, status: 200, json: async () => adminUser };
      }
      if (url.endsWith('/api/ping')) {
        return { ok: true, status: 200, json: async () => ({ status: 'ok', service: 'sistem-mkb' }) };
      }
      if (url.includes('/api/item-gudang/menipis')) {
        return { ok: true, status: 200, json: async () => [] };
      }
      if (url.includes('/api/laporan')) {
        return {
          ok: true,
          status: 200,
          json: async () => ({
            dari: '2026-12-16',
            sampai: '2026-12-16',
            totalPengunjung: 12,
            totalPendapatan: 300000,
            perKategori: [],
            hewanAktif: 8,
            jumlahKandang: 4,
            itemStokMenipis: 0,
            permintaanMenunggu: 0,
          }),
        };
      }
      return { ok: true, status: 200, json: async () => [] };
    });
    vi.stubGlobal('fetch', fetchMock);

    const user = userEvent.setup();
    renderAt('/login');

    await user.click(screen.getByRole('button', { name: 'Admin' }));
    await user.click(screen.getByRole('button', { name: 'Masuk ke Sistem' }));

    expect(await screen.findByText(/Terhubung: sistem-mkb/)).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Tiket' })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Laporan & Audit' })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Spesies' })).toBeInTheDocument();
  });

  it('menampilkan pesan galat saat backend tidak dapat dihubungi di beranda', async () => {
    window.localStorage.setItem('mkb_auth_token', 'tok-zk');
    const zkUser = {
      id: 3,
      nama: 'Budi Zookeeper',
      username: 'zookeeper',
      role: 'ZOOKEEPER',
      aktif: true,
      hakAkses: [],
      spesialisasi: [],
    };

    const fetchMock = vi.fn().mockImplementation(async (url: string) => {
      if (url.endsWith('/api/auth/me')) {
        return { ok: true, status: 200, json: async () => zkUser };
      }
      if (url.endsWith('/api/ping')) {
        throw new TypeError('Failed to fetch');
      }
      return { ok: true, status: 200, json: async () => [] };
    });
    vi.stubGlobal('fetch', fetchMock);

    renderAt('/');
    expect(await screen.findByRole('alert')).toHaveTextContent(/Tidak dapat terhubung/);
    expect(screen.getByRole('link', { name: 'Pakan' })).toBeInTheDocument();
    expect(screen.queryByRole('link', { name: 'Tiket' })).not.toBeInTheDocument();
  });
});
