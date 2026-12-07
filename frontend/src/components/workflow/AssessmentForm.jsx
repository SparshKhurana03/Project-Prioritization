import Field from '../Field.jsx';
import { num, useForm } from './useForm.js';

export default function AssessmentForm({ initial, busy, onSubmit }) {
  const { values, onChange } = useForm({
    summary: initial?.summary ?? '',
    feasibilityScore: initial?.feasibilityScore ?? '',
    annualHoursSaved: initial?.businessValue?.annualHoursSaved ?? '',
    annualCostSavedInr: initial?.businessValue?.annualCostSavedInr ?? '',
    daysNeeded: initial?.daysNeeded ?? '',
    costOfImplementation: initial?.costOfImplementation ?? '',
    evaluator: initial?.evaluator ?? '',
  });

  const submit = (e) => {
    e.preventDefault();
    onSubmit({
      summary: values.summary,
      feasibilityScore: num(values.feasibilityScore),
      annualHoursSaved: num(values.annualHoursSaved),
      annualCostSavedInr: num(values.annualCostSavedInr),
      daysNeeded: num(values.daysNeeded),
      costOfImplementation: num(values.costOfImplementation),
      evaluator: values.evaluator,
    });
  };

  return (
    <form className="card form" onSubmit={submit}>
      <h3>{initial ? 'Update requirements assessment' : 'Record requirements assessment'}</h3>
      <Field as="textarea" label="Clarified scope / feasibility" name="summary" rows={3} value={values.summary} onChange={onChange} />
      <div className="grid-3">
        <Field label="Feasibility (1-5)" name="feasibilityScore" type="number" min={1} max={5} value={values.feasibilityScore} onChange={onChange} />
        <Field label="Annual hours saved" name="annualHoursSaved" type="number" min={0} step="0.5" value={values.annualHoursSaved} onChange={onChange} />
        <Field label="Annual cost saved (INR)" name="annualCostSavedInr" type="number" min={0} step="0.01" value={values.annualCostSavedInr} onChange={onChange} />
        <Field label="Days needed (1 FTE)" name="daysNeeded" type="number" min={1} value={values.daysNeeded} onChange={onChange} />
        <Field label="Cost of implementation (INR)" name="costOfImplementation" type="number" min={0} step="0.01" value={values.costOfImplementation} onChange={onChange} />
        <Field label="Evaluator" name="evaluator" value={values.evaluator} onChange={onChange} />
      </div>
      <button type="submit" disabled={busy}>Save assessment</button>
    </form>
  );
}
