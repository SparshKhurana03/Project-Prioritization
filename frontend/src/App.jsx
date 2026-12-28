import { NavLink, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './auth/AuthContext.jsx';
import LoginPage from './pages/LoginPage.jsx';
import ProjectListPage from './pages/ProjectListPage.jsx';
import NewProjectPage from './pages/NewProjectPage.jsx';
import ProjectDetailPage from './pages/ProjectDetailPage.jsx';
import BacklogPage from './pages/BacklogPage.jsx';
import ActivityPage from './pages/ActivityPage.jsx';
import { label } from './format.js';

function AppShell() {
  const { user, loading, logout, hasRole } = useAuth();

  if (loading) return <p className="muted" style={{ padding: '2rem' }}>Checking session…</p>;
  if (!user) return <LoginPage />;

  return (
    <div className="shell">
      <header className="topbar">
        <NavLink to="/" className="brand-link">
          <span className="brand-mark">PP</span>
          <span className="brand">Project Prioritisation Portal</span>
        </NavLink>
        <nav>
          <NavLink to="/" end>Projects</NavLink>
          <NavLink to="/backlog">Backlog</NavLink>
          <NavLink to="/activity">Activity</NavLink>
          {hasRole('REQUESTER') && <NavLink to="/new" className="nav-cta">+ New request</NavLink>}
          <span className="nav-divider" aria-hidden="true" />
          <span className="user-chip">
            <strong>{user.username}</strong>
            <span className="user-chip-role">{user.roles.map(label).join(', ')}</span>
          </span>
          <button type="button" className="secondary btn-sm" onClick={logout}>Sign out</button>
        </nav>
      </header>
      <main className="content">
        <Routes>
          <Route path="/" element={<ProjectListPage />} />
          <Route path="/new" element={<NewProjectPage />} />
          <Route path="/projects/:id" element={<ProjectDetailPage />} />
          <Route path="/backlog" element={<BacklogPage />} />
          <Route path="/activity" element={<ActivityPage />} />
          <Route path="*" element={<p>Page not found.</p>} />
        </Routes>
      </main>
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <AppShell />
    </AuthProvider>
  );
}
