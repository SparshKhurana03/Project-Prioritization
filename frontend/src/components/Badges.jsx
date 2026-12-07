import { label } from '../format.js';

export function StatusBadge({ status }) {
  return <span className={`badge status-${status?.toLowerCase()}`}>{label(status)}</span>;
}

export function PriorityBadge({ band }) {
  if (!band) return <span className="muted">Not scored</span>;
  return <span className={`badge band-${band.toLowerCase()}`}>{label(band)}</span>;
}
