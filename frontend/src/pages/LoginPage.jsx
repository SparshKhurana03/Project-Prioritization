import { useState } from 'react';
import ErrorBanner from '../components/ErrorBanner.jsx';
import Field from '../components/Field.jsx';
import { useAuth } from '../auth/AuthContext.jsx';

const DEMO_USERS = [
  { username: 'requester', password: 'requester123', role: 'Requester', badge: 'role-requester', desc: 'Create drafts, submit requests, and record feedback' },
  { username: 'evaluator', password: 'evaluator123', role: 'Evaluator', badge: 'role-evaluator', desc: 'Start review, assess scope, score, and resubmit' },
  { username: 'hod', password: 'hod123', role: 'HOD', badge: 'role-hod', desc: 'Approve, reject, or request rework' },
  { username: 'itba', password: 'itba123', role: 'IT-BA Lead', badge: 'role-itba', desc: 'Pick backlog, attach BRD, track tasks, complete' },
];

export default function LoginPage() {
  const { login } = useAuth();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);

  const signIn = async (u, p) => {
    setBusy(true);
    setError(null);
    try {
      await login(u, p);
    } catch (err) {
      setError(err);
    } finally {
      setBusy(false);
    }
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    signIn(username.trim(), password);
  };

  return (
    <div className="auth-page">
      <div className="auth-container">
        <div className="auth-brand">
          <div className="brand-mark">PP</div>
          <h1>Project Prioritisation Portal</h1>
          <p>Intake, scoring, approvals, delivery tracking, and audit logs</p>
        </div>

        <form className="auth-card form" onSubmit={handleSubmit}>
          <h2>Sign in to your account</h2>
          <ErrorBanner error={error} />
          <Field
            label="Username"
            name="username"
            placeholder="e.g. hod"
            autoComplete="username"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
          />
          <Field
            label="Password"
            name="password"
            type="password"
            placeholder="Enter password"
            autoComplete="current-password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
          />
          <button type="submit" className="btn-full" disabled={busy}>
            {busy ? 'Signing in…' : 'Sign in'}
          </button>
        </form>

        <div className="auth-divider">Quick demo sign-in</div>

        <div className="role-grid">
          {DEMO_USERS.map((u) => (
            <button
              key={u.username}
              type="button"
              className="role-card"
              disabled={busy}
              onClick={() => signIn(u.username, u.password)}
            >
              <div className="role-card-top">
                <span className="role-card-title">{u.role}</span>
                <span className={`role-card-user ${u.badge}`}>{u.username}</span>
              </div>
              <span className="role-card-desc">{u.desc}</span>
            </button>
          ))}
        </div>

        <p className="auth-hint">
          Protected by Spring Security · Demo passwords: <code>&lt;username&gt;123</code>
        </p>
      </div>
    </div>
  );
}
