import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getActivity } from '../api/projects.js';
import { StatusBadge } from '../components/Badges.jsx';
import ErrorBanner from '../components/ErrorBanner.jsx';
import { useReferenceData } from '../hooks/useReferenceData.js';
import { fmtInstant, label } from '../format.js';

export default function ActivityPage() {
  const { data: ref } = useReferenceData();
  const [eventType, setEventType] = useState('');
  const [events, setEvents] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    setError(null);
    getActivity({ limit: 100, eventType: eventType || undefined })
      .then(setEvents)
      .catch(setError);
  }, [eventType]);

  return (
    <div>
      <div className="page-head">
        <div>
          <h1>Activity Feed &amp; Audit Log</h1>
          <p className="muted">Newest lifecycle events and audit records across all projects.</p>
        </div>
        <select aria-label="Filter by event type" value={eventType} onChange={(e) => setEventType(e.target.value)}>
          <option value="">All events</option>
          {(ref?.eventTypes ?? []).map((type) => (
            <option key={type} value={type}>{label(type)}</option>
          ))}
        </select>
      </div>

      <ErrorBanner error={error} />

      {!events ? (
        <p className="muted">Loading activity…</p>
      ) : events.length === 0 ? (
        <p className="muted">No activity recorded yet.</p>
      ) : (
        <div className="card">
          <ol className="timeline">
            {events.map((ev) => (
              <li key={ev.id}>
                <div>
                  <strong>{label(ev.eventType)}</strong>{' '}
                  <span className="muted">by {ev.actor}</span>{' '}
                  <span className="muted small">· {fmtInstant(ev.occurredAt)}</span>
                </div>
                <div>
                  <Link to={`/projects/${ev.projectId}`}>{ev.projectSummary || ev.projectId}</Link>
                </div>
                <div className="small">
                  {ev.fromStatus && ev.fromStatus !== ev.toStatus ? (
                    <>
                      <StatusBadge status={ev.fromStatus} /> → <StatusBadge status={ev.toStatus} />
                    </>
                  ) : (
                    <StatusBadge status={ev.toStatus} />
                  )}
                  {ev.details && <span className="muted"> — {ev.details}</span>}
                </div>
              </li>
            ))}
          </ol>
        </div>
      )}
    </div>
  );
}
