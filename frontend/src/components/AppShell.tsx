import { useEffect, useRef, useState, type ReactNode } from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import { LogOut, Menu, X } from 'lucide-react';
import { useAuth } from '../auth/AuthContext';
import { hasRole, ROLE_LABEL } from '../auth/rbac';
import { MODULES } from '../modules';

export function AppShell({ children }: { children: ReactNode }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [drawerOpen, setDrawerOpen] = useState(false);
  const menuBtnRef = useRef<HTMLButtonElement>(null);

  const visibleModules = MODULES.filter((m) => hasRole(user, ...m.roles));
  const groups = Array.from(new Set(visibleModules.map((m) => m.group)));

  useEffect(() => {
    if (!drawerOpen) return;
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        setDrawerOpen(false);
        menuBtnRef.current?.focus();
      }
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [drawerOpen]);

  async function handleLogout() {
    await logout();
    navigate('/login', { replace: true });
  }

  const navContent = (
    <>
      <div className="brand">
        <span className="brand-name">Kebun Binatang</span>
        <span className="brand-sub">Sistem MKB</span>
      </div>

      <nav className="sidebar-nav" aria-label="Menu utama">
        <div className="nav-group">
          <NavLink to="/" end className="nav-link" onClick={() => setDrawerOpen(false)}>
            Beranda
          </NavLink>
        </div>
        {groups.map((group) => (
          <div key={group} className="nav-group">
            <p className="nav-heading">{group}</p>
            {visibleModules
              .filter((m) => m.group === group)
              .map((m) => (
                <NavLink key={m.path} to={m.path} className="nav-link" onClick={() => setDrawerOpen(false)}>
                  {m.label}
                </NavLink>
              ))}
          </div>
        ))}
      </nav>

      {user ? (
        <div className="sidebar-footer">
          <div className="user-chip">
            <span className="user-chip-name">{user.nama}</span>
            <span className="user-chip-role">{ROLE_LABEL[user.role]}</span>
          </div>
          <button type="button" className="btn-sidebar-logout" onClick={() => void handleLogout()}>
            <LogOut size={16} aria-hidden="true" />
            <span>Keluar</span>
          </button>
        </div>
      ) : null}
    </>
  );

  return (
    <div className="shell">
      <a href="#main-content" className="skip-link">
        Lewati ke konten utama
      </a>

      <aside className="sidebar">{navContent}</aside>

      <div>
        <header className="mobile-topbar">
          <span className="brand-name">Sistem MKB</span>
          <button
            ref={menuBtnRef}
            type="button"
            className="mobile-menu-btn"
            aria-expanded={drawerOpen}
            aria-controls="mobile-nav-drawer"
            onClick={() => setDrawerOpen((v) => !v)}
          >
            <Menu size={18} aria-hidden="true" />
            <span>Menu</span>
          </button>
        </header>

        {drawerOpen ? (
          <div
            className="mobile-drawer-backdrop"
            role="presentation"
            onClick={(e) => {
              if (e.target === e.currentTarget) {
                setDrawerOpen(false);
                menuBtnRef.current?.focus();
              }
            }}
          >
            <div id="mobile-nav-drawer" className="mobile-drawer" role="dialog" aria-modal="true" aria-label="Menu navigasi">
              <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
                <button
                  type="button"
                  className="mobile-menu-btn"
                  aria-label="Tutup menu"
                  onClick={() => {
                    setDrawerOpen(false);
                    menuBtnRef.current?.focus();
                  }}
                >
                  <X size={18} aria-hidden="true" />
                  <span>Tutup</span>
                </button>
              </div>
              {navContent}
            </div>
          </div>
        ) : null}

        <main id="main-content" className="content" tabIndex={-1}>
          {children}
        </main>
      </div>
    </div>
  );
}
