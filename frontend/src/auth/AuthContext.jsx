import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { setAuthToken } from '../api/client.js';
import { getCurrentUser } from '../api/projects.js';

const STORAGE_KEY = 'portal_auth_token';
const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(() => Boolean(sessionStorage.getItem(STORAGE_KEY)));

  useEffect(() => {
    const saved = sessionStorage.getItem(STORAGE_KEY);
    if (!saved) return;
    setAuthToken(saved);
    getCurrentUser()
      .then(setUser)
      .catch(() => {
        sessionStorage.removeItem(STORAGE_KEY);
        setAuthToken(null);
        setUser(null);
      })
      .finally(() => setLoading(false));
  }, []);

  const login = async (username, password) => {
    const token = btoa(`${username}:${password}`);
    setAuthToken(token);
    try {
      const me = await getCurrentUser();
      sessionStorage.setItem(STORAGE_KEY, token);
      setUser(me);
      return me;
    } catch (err) {
      setAuthToken(null);
      sessionStorage.removeItem(STORAGE_KEY);
      throw err;
    }
  };

  const logout = () => {
    setAuthToken(null);
    sessionStorage.removeItem(STORAGE_KEY);
    setUser(null);
  };

  const value = useMemo(() => {
    const roles = user?.roles ?? [];
    return {
      user,
      roles,
      loading,
      login,
      logout,
      hasRole: (role) => roles.includes(role),
    };
  }, [user, loading]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
