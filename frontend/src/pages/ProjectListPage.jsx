import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { listProjects } from '../api/projects.js';
import { PriorityBadge, StatusBadge } from '../components/Badges.jsx';
import ErrorBanner from '../components/ErrorBanner.jsx';
import { EnumSelect } from '../components/Field.jsx';
import { useReferenceData } from '../hooks/useReferenceData.js';
import { fmtDate, fmtPct, label } from '../format.js';

export default function ProjectListPage() {
  const { data: ref } = useReferenceData();
  const [status, setStatus] = useState('');
  const [rows, setRows] = useState(null);
  const [error, setError] = useState(null);
  const [byPriority, setByPriority] = useState(false);

  useEffect(() => {
    setRows(null);
    setError(null);
    listProjects(status || undefined).then(setRows).catch(setError);
  }, [status]);

  return (
    <div>
      <div className="page-head">
        <h1>Projects</h1>
        <EnumSelect label="Status" name="status" value={status} onChange={(e) => setStatus(e.target.value)}
                    options={ref?.projectStatuses ?? []} placeholder="All statuses" />
        <label className="checkbox">
          <input type="checkbox" checked={byPriority} onChange={(e) => setByPriority(e.target.checked)} /> Sort by priority
        </label>
      </div>
      <ErrorBanner error={error} />
      {!rows && !error && <p className="muted">Loading…</p>}
      {rows && rows.length === 0 && <p className="muted">No projects match. <Link to="/new">Create a request</Link>.</p>}
      {rows && rows.length > 0 && (
        <ProjectTable rows={byPriority ? [...rows].sort((a, b) => (b.priorityPercentage || 0) - (a.priorityPercentage || 0)) : rows} />
      )}
    </div>
  );
}

export function ProjectTable({ rows, ranked = false }) {
  return (
    <table className="table">
      <thead>
        <tr>
          {ranked && <th>#</th>}
          <th>Request</th><th>BU</th><th>Type</th><th>Required by</th><th>Status</th><th>Priority</th><th>Score</th>
        </tr>
      </thead>
      <tbody>
        {rows.map((p, i) => (
          <tr key={p.id}>
            {ranked && <td>{i + 1}</td>}
            <td><Link to={`/projects/${p.id}`}>{p.requirementsSummary}</Link><div className="muted small">{p.requesterName} · {p.department}</div></td>
            <td>{p.businessUnit}</td>
            <td>{label(p.requestType)}</td>
            <td>{fmtDate(p.requiredBy)}</td>
            <td><StatusBadge status={p.status} /></td>
            <td><PriorityBadge band={p.priorityBand} /></td>
            <td>{fmtPct(p.priorityPercentage)}</td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}
