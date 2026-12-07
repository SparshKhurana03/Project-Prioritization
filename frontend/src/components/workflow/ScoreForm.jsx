import Field from '../Field.jsx';
import { useForm } from './useForm.js';

const CRITERIA = [
  ['businessImpact', 'Business impact', 'Expected benefit breadth and magnitude', 0.25],
  ['strategicAlignment', 'Strategic alignment', 'Fit with approved business / technology objectives', 0.2],
  ['urgencyCompliance', 'Urgency / compliance', 'Deadline, audit, safety or regulatory pressure', 0.15],
  ['dataReadiness', 'Data readiness', 'Availability and quality of required data', 0.15],
  ['feasibilitySkills', 'Feasibility / skills', 'Technical viability and available capability', 0.15],
  ['reuseScale', 'Reuse / scale potential', 'Reuse across plants, departments or processes', 0.1],
];

function band(pct) {
  if (pct > 85) return 'CRITICAL';
  if (pct > 70) return 'HIGH';
  if (pct > 50) return 'MEDIUM';
  return 'LOW';
}

export default function ScoreForm({ busy, onSubmit }) {
  const { values, onChange } = useForm({
    businessImpact: 3, strategicAlignment: 3, urgencyCompliance: 3,
    dataReadiness: 3, feasibilitySkills: 3, reuseScale: 3, evaluator: '',
  });

  const priority = CRITERIA.reduce((sum, [key, , , w]) => sum + values[key] * w * 100, 0) / 5;

  const submit = (e) => {
    e.preventDefault();
    const body = { evaluator: values.evaluator };
    CRITERIA.forEach(([key]) => { body[key] = Number(values[key]); });
    onSubmit(body);
  };

  return (
    <form className="card form" onSubmit={submit}>
      <h3>Score and prioritise</h3>
      <div className="criteria">
        {CRITERIA.map(([key, title, hint, w]) => (
          <Field key={key} as="select" name={key} value={values[key]} onChange={onChange}
                 label={`${title} (${w * 100}%)`} hint={hint}>
            {[1, 2, 3, 4, 5].map((n) => <option key={n} value={n}>{n}</option>)}
          </Field>
        ))}
      </div>
      <p>Priority: <strong>{priority}%</strong> ({band(priority)})</p>
      <Field label="Evaluator" name="evaluator" value={values.evaluator} onChange={onChange} />
      <button type="submit" disabled={busy}>Calculate score</button>
    </form>
  );
}
