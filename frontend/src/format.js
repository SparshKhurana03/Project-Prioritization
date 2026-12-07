const ZONE = 'Asia/Kolkata';

export const label = (value) =>
  value ? value.toLowerCase().replace(/_/g, ' ').replace(/^./, (c) => c.toUpperCase()) : '';

export const fmtDate = (iso) =>
  iso ? new Date(`${iso}T00:00:00`).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' }) : '—';

export const fmtInstant = (iso) =>
  iso
    ? new Date(iso).toLocaleString('en-IN', { timeZone: ZONE, day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' })
    : '—';

/** Percentages arrive as JSON numbers from BigDecimal (e.g. 84.00 -> 84); always show two decimals. */
export const fmtPct = (n) => (n === null || n === undefined ? '—' : `${Number(n).toFixed(2)}%`);

export const fmtInr = (n) =>
  n === null || n === undefined ? '—' : `₹${Number(n).toLocaleString('en-IN', { maximumFractionDigits: 2 })}`;
