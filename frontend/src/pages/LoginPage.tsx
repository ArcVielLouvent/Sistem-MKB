import { useState, type FormEvent } from 'react';
import { Navigate, useNavigate } from 'react-router-dom';
import { fieldErrorsOf, messageOf } from '../api/client';
import { useAuth } from '../auth/AuthContext';
import { ErrorAlert } from '../components/Feedback';

const DEMO_ACCOUNTS = [
  { username: 'admin', label: 'Admin' },
  { username: 'koordinator', label: 'Koordinator' },
  { username: 'zookeeper', label: 'Zookeeper' },
  { username: 'dokter', label: 'Dokter Hewan' },
  { username: 'gudang', label: 'Staf Gudang' },
  { username: 'kepala', label: 'Kepala Gudang' },
];

export default function LoginPage() {
  const { user, login } = useAuth();
  const navigate = useNavigate();

  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});

  if (user) {
    return <Navigate to="/" replace />;
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setFieldErrors({});
    setSubmitting(true);
    try {
      await login({ username: username.trim(), password });
      navigate('/', { replace: true });
    } catch (err) {
      setError(messageOf(err));
      setFieldErrors(fieldErrorsOf(err));
    } finally {
      setSubmitting(false);
    }
  }

  function fillDemo(demoUsername: string) {
    setUsername(demoUsername);
    setPassword('password123');
    setError(null);
    setFieldErrors({});
  }

  return (
    <div className="login-shell">
      <section className="login-intro" aria-label="Informasi sistem">
        <div>
          <h1>Sistem Manajemen Kebun Binatang</h1>
          <p style={{ marginTop: '0.75rem' }}>
            Panel operasional terpadu untuk pencatatan satwa, jadwal pemberian pakan, rekam medis,
            inventaris gudang, dan transaksi tiket pengunjung.
          </p>
        </div>
        <div>
          <p style={{ fontSize: '0.9rem' }}>
            Setiap akun memiliki hak akses sesuai peran tugasnya. Gunakan akun staf yang terdaftar
            di sistem atau pilih akun contoh profil pengembangan di samping.
          </p>
        </div>
      </section>

      <main className="login-card">
        <div>
          <h2>Masuk ke Panel Staf</h2>
          <p className="muted" style={{ marginTop: '0.25rem' }}>
            Masukkan username dan password akun staf Anda.
          </p>
        </div>

        <ErrorAlert message={error} />

        <form onSubmit={(e) => void handleSubmit(e)} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <div className="field">
            <label htmlFor="login-username">Username</label>
            <input
              id="login-username"
              className="input"
              type="text"
              autoComplete="username"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              aria-invalid={Boolean(fieldErrors.username)}
              required
            />
            {fieldErrors.username ? <span className="field-error">{fieldErrors.username}</span> : null}
          </div>

          <div className="field">
            <label htmlFor="login-password">Password</label>
            <input
              id="login-password"
              className="input"
              type="password"
              autoComplete="current-password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              aria-invalid={Boolean(fieldErrors.password)}
              required
            />
            {fieldErrors.password ? <span className="field-error">{fieldErrors.password}</span> : null}
          </div>

          <button type="submit" className="btn btn-primary" disabled={submitting}>
            {submitting ? 'Memproses...' : 'Masuk ke Sistem'}
          </button>
        </form>

        <div style={{ borderTop: '1px solid var(--line)', paddingTop: '1rem' }}>
          <p className="muted" style={{ fontSize: '0.85rem', marginBottom: '0.5rem' }}>
            Akun contoh profil dev (password: <code>password123</code>):
          </p>
          <div className="demo-accounts">
            {DEMO_ACCOUNTS.map((acc) => (
              <button
                key={acc.username}
                type="button"
                className="btn btn-sm"
                onClick={() => fillDemo(acc.username)}
              >
                {acc.label}
              </button>
            ))}
          </div>
        </div>
      </main>
    </div>
  );
}
