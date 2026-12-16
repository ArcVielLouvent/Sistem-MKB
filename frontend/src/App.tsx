import type { ReactNode } from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './auth/AuthContext';
import { hasRole } from './auth/rbac';
import { AppShell } from './components/AppShell';
import { EmptyState, LoadingState } from './components/Feedback';
import GudangPage from './pages/GudangPage';
import HewanPage from './pages/HewanPage';
import Home from './pages/Home';
import JadwalPage from './pages/JadwalPage';
import KandangPage from './pages/KandangPage';
import KesehatanPage from './pages/KesehatanPage';
import LaporanPage from './pages/LaporanPage';
import LoginPage from './pages/LoginPage';
import PakanPage from './pages/PakanPage';
import PengadaanPage from './pages/PengadaanPage';
import PermintaanPage from './pages/PermintaanPage';
import SpesiesPage from './pages/SpesiesPage';
import StaffPage from './pages/StaffPage';
import TiketPage from './pages/TiketPage';
import type { RoleStaff } from './types';

function ProtectedShell({ children }: { children: ReactNode }) {
  const { user, loading } = useAuth();
  if (loading) {
    return (
      <div style={{ padding: '2rem', maxWidth: 480, margin: '4rem auto' }}>
        <LoadingState label="Memeriksa sesi login..." />
      </div>
    );
  }
  if (!user) {
    return <Navigate to="/login" replace />;
  }
  return <AppShell>{children}</AppShell>;
}

function RoleGuard({ roles, children }: { roles: RoleStaff[]; children: ReactNode }) {
  const { user } = useAuth();
  if (!hasRole(user, ...roles)) {
    return (
      <EmptyState
        title="Akses tidak tersedia untuk peran Anda"
        description="Gunakan menu navigasi di samping untuk membuka modul yang sesuai dengan tugas Anda."
      />
    );
  }
  return <>{children}</>;
}

export default function App() {
  return (
    <AuthProvider>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route
          path="/"
          element={
            <ProtectedShell>
              <Home />
            </ProtectedShell>
          }
        />
        <Route
          path="/spesies"
          element={
            <ProtectedShell>
              <SpesiesPage />
            </ProtectedShell>
          }
        />
        <Route
          path="/kandang"
          element={
            <ProtectedShell>
              <KandangPage />
            </ProtectedShell>
          }
        />
        <Route
          path="/hewan"
          element={
            <ProtectedShell>
              <HewanPage />
            </ProtectedShell>
          }
        />
        <Route
          path="/pakan"
          element={
            <ProtectedShell>
              <RoleGuard roles={['ZOOKEEPER', 'KOORDINATOR_ZOOKEEPER']}>
                <PakanPage />
              </RoleGuard>
            </ProtectedShell>
          }
        />
        <Route
          path="/kesehatan"
          element={
            <ProtectedShell>
              <RoleGuard roles={['DOKTER_HEWAN', 'ZOOKEEPER', 'ADMIN']}>
                <KesehatanPage />
              </RoleGuard>
            </ProtectedShell>
          }
        />
        <Route
          path="/gudang"
          element={
            <ProtectedShell>
              <GudangPage />
            </ProtectedShell>
          }
        />
        <Route
          path="/permintaan"
          element={
            <ProtectedShell>
              <RoleGuard roles={['ZOOKEEPER', 'DOKTER_HEWAN', 'STAF_GUDANG', 'KOORDINATOR_ZOOKEEPER', 'KEPALA_GUDANG']}>
                <PermintaanPage />
              </RoleGuard>
            </ProtectedShell>
          }
        />
        <Route
          path="/pengadaan"
          element={
            <ProtectedShell>
              <RoleGuard roles={['STAF_GUDANG', 'KEPALA_GUDANG']}>
                <PengadaanPage />
              </RoleGuard>
            </ProtectedShell>
          }
        />
        <Route
          path="/staf"
          element={
            <ProtectedShell>
              <RoleGuard roles={['ADMIN', 'KOORDINATOR_ZOOKEEPER']}>
                <StaffPage />
              </RoleGuard>
            </ProtectedShell>
          }
        />
        <Route
          path="/jadwal"
          element={
            <ProtectedShell>
              <RoleGuard roles={['ADMIN', 'KOORDINATOR_ZOOKEEPER', 'ZOOKEEPER', 'DOKTER_HEWAN']}>
                <JadwalPage />
              </RoleGuard>
            </ProtectedShell>
          }
        />
        <Route
          path="/tiket"
          element={
            <ProtectedShell>
              <RoleGuard roles={['ADMIN']}>
                <TiketPage />
              </RoleGuard>
            </ProtectedShell>
          }
        />
        <Route
          path="/laporan"
          element={
            <ProtectedShell>
              <RoleGuard roles={['ADMIN']}>
                <LaporanPage />
              </RoleGuard>
            </ProtectedShell>
          }
        />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </AuthProvider>
  );
}
