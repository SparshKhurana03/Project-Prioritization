import Field from '../Field.jsx';
import { useReferenceData } from '../../hooks/useReferenceData.js';
import { useForm } from './useForm.js';

const CRITERIA = [
  ['businessImpact', 'Business impact', 'Expected benefit breadth and magnitude'],
  ['strategicAlignment', 'Strategic alignment', 'Fit with approved business / technology objectives'],
  ['urgencyCompliance', 'Urgency / compliance', 'Deadline, audit, safety or regulatory pressure'],
  ['dataReadiness', 'Data readiness', 'Availability and quality of required data'],
  ['feasibilitySkills', 'Feasibility / skills', 'Technical viability and available capability'],
  ['reuseScale', 'Reuse / scale potential', 'Reuse across plants, departments or processes'],
];

export default function ScoreForm({ busy, onSubmit }) {
  const { data: ref } = useReferenceData();
  const weights = ref?.scoringWeights;
  const { values, onChange } = useForm({
    businessImpact: 3, strategicAlignment: 3, urgencyCompliance: 3,
    dataReadiness: 3, feasibilitySkills: 3, reuseScale: 3, evaluator: '',
  });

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
        {CRITERIA.map(([key, title, hint]) => {
          const weight = weights?.[key];
          const text = weight !== undefined ? `${title} (${weight}%)` : title;
          return (
            <Field key={key} as="select" name={key} value={values[key]} onChange={onChange}
                   label={text} hint={hint}>
              {[1, 2, 3, 4, 5].map((n) => <option key={n} value={n}>{n}</option>)}
            </Field>
          );
        })}
      </div>
      <p className="muted small">The authoritative priority percentage and band are calculated by the server.</p>
      <Field label="Evaluator" name="evaluator" value={values.evaluator} onChange={onChange} />
      <button type="submit" disabled={busy}>Calculate score</button>
    </form>
  );
}
