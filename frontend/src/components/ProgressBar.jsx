import { fmtPct } from '../format.js';

export default function ProgressBar({ value }) {
  const pct = Math.max(0, Math.min(100, Number(value) || 0));
  return (
    <div className="progress" aria-label={`Progress ${fmtPct(value)}`}>
      <div className="progress-fill" style={{ width: `${pct}%` }} />
      <span className="progress-label">{fmtPct(value)}</span>
    </div>
  );
}
