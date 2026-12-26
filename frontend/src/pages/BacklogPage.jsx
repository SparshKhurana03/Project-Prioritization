import { useEffect, useState } from 'react';
import { getBacklog } from '../api/projects.js';
import ErrorBanner from '../components/ErrorBanner.jsx';
import { ProjectTable } from './ProjectListPage.jsx';

export default function BacklogPage() {
  const [rows, setRows] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    setRows(null);
    setError(null);
    getBacklog().then(setRows).catch(setError);
  }, []);

  return (
    <div>
      <div className="page-head">
        <h1>Backlog</h1>
      </div>
      <p className="muted">
        Approved and picked projects ordered by priority score, business impact, required-by date, and submission time.
      </p>
      <ErrorBanner error={error} />
      {!rows && !error && <p className="muted">Loading…</p>}
      {rows && rows.length === 0 && <p className="muted">No approved or picked projects in the backlog yet.</p>}
      {rows && rows.length > 0 && <ProjectTable rows={rows} ranked />}
    </div>
  );
}
