import { useState } from 'react';
import ErrorBanner from '../components/ErrorBanner.jsx';
import Field from '../components/Field.jsx';
import { useAuth } from '../auth/AuthContext.jsx';

const DEMO_USERS = [
  ['requester', 'requester123', 'Requester', 'Create drafts, submit, and record feedback'],
  ['evaluator', 'evaluator123', 'Evaluator', 'Start review, record assessment, score, and resubmit'],
  ['hod', 'hod123', 'HOD', 'Approve, reject, or request rework'],
  ['itba', 'itba123', 'IT-BA Lead', 'Pick backlog items, attach BRD, manage tasks, complete'],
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
    <div className="shell">
      <header className="topbar">
        <span className="brand">Project Prioritisation Portal</span>
      </header>
      <main className="content">
        <form className="card form narrow" onSubmit={handleSubmit}>
          <h1>Sign in</h1>
          <p className="muted">Choose a demo role or sign in with your credentials. Access is enforced by Spring Security on the backend.</p>
          <ErrorBanner error={error} />
          <Field label="Username" name="username" value={username} onChange={(e) => setUsername(e.target.value)} />
          <Field label="Password" name="password" type="password" value={password} onChange={(e) => setPassword(e.target.value)} />
          <button type="submit" disabled={busy}>Sign in</button>
        </form>

        <section className="card narrow" style={{ marginTop: '1rem' }}>
          <h2>Quick demo sign-in</h2>
          <div className="button-row" style={{ flexWrap: 'wrap', gap: '0.5rem' }}>
            {DEMO_USERS.map(([u, p, roleLabel, desc]) => (
              <button key={u} type="button" disabled={busy} onClick={() => signIn(u, p)} title={desc}>
                {roleLabel} ({u})
              </button>
            ))}
          </div>
          <p className="muted small" style={{ marginTop: '0.75rem' }}>
            Demo passwords follow <code>&lt;username&gt;123</code> (e.g. <code>hod</code> / <code>hod123</code>).
          </p>
        </section>
      </main>
    </div>
  );
}
