import { createContext, useCallback, useContext, useEffect, useState, type ReactNode } from 'react';
import { api, setAuthToken, setUnauthorizedHandler } from '../api/client';
import type { LoginReq, StaffResponse, TokenResponse } from '../types';

const STORAGE_KEY = 'mkb_auth_token';

interface AuthContextValue {
  user: StaffResponse | null;
  token: string | null;
  loading: boolean;
  login: (req: LoginReq) => Promise<StaffResponse>;
  logout: () => Promise<void>;
  refreshUser: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | null>(null);

function readStoredToken(): string | null {
  try {
    return window.localStorage.getItem(STORAGE_KEY);
  } catch {
    return null;
  }
}

function writeStoredToken(token: string | null) {
  try {
    if (token) {
      window.localStorage.setItem(STORAGE_KEY, token);
    } else {
      window.localStorage.removeItem(STORAGE_KEY);
    }
  } catch {
    // abaikan jika storage diblokir
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(() => {
    const t = readStoredToken();
    setAuthToken(t);
    return t;
  });
  const [user, setUser] = useState<StaffResponse | null>(null);
  const [loading, setLoading] = useState<boolean>(() => Boolean(readStoredToken()));

  const clearSession = useCallback(() => {
    setAuthToken(null);
    writeStoredToken(null);
    setToken(null);
    setUser(null);
  }, []);

  useEffect(() => {
    setUnauthorizedHandler(clearSession);
    return () => setUnauthorizedHandler(null);
  }, [clearSession]);

  const refreshUser = useCallback(async () => {
    if (!token) {
      setUser(null);
      setLoading(false);
      return;
    }
    try {
      const me = await api.get<StaffResponse>('/api/auth/me');
      setUser(me);
    } catch {
      clearSession();
    } finally {
      setLoading(false);
    }
  }, [token, clearSession]);

  useEffect(() => {
    if (!token) return;
    let active = true;
    api
      .get<StaffResponse>('/api/auth/me')
      .then((me) => {
        if (active) setUser(me);
      })
      .catch(() => {
        if (active) clearSession();
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [token, clearSession]);

  const login = useCallback(async (req: LoginReq) => {
    const res = await api.post<TokenResponse>('/api/auth/login', req);
    setAuthToken(res.token);
    writeStoredToken(res.token);
    setToken(res.token);
    setUser(res.user);
    setLoading(false);
    return res.user;
  }, []);

  const logout = useCallback(async () => {
    try {
      if (token) {
        await api.post('/api/auth/logout');
      }
    } catch {
      // tetap bersihkan sesi lokal walau server gagal merespons
    } finally {
      clearSession();
    }
  }, [token, clearSession]);

  return (
    <AuthContext.Provider value={{ user, token, loading, login, logout, refreshUser }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth harus dipanggil di dalam AuthProvider');
  return ctx;
}
