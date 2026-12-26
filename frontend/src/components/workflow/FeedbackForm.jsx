import Field from '../Field.jsx';
import { num, useForm } from './useForm.js';

export default function FeedbackForm({ initial, busy, onSubmit }) {
  const { values, onChange } = useForm({
    actualTimeSavedHours: initial?.actualTimeSavedHours ?? '',
    actualCostSavedInr: initial?.actualCostSavedInr ?? '',
    numberOfUsers: initial?.numberOfUsers ?? 0,
    adoptionPercentage: initial?.adoptionPercentage ?? '',
    comment: initial?.comment ?? '',
  });

  const submit = (e) => {
    e.preventDefault();
    onSubmit({
      actualTimeSavedHours: values.actualTimeSavedHours === '' ? null : num(values.actualTimeSavedHours),
      actualCostSavedInr: values.actualCostSavedInr === '' ? null : num(values.actualCostSavedInr),
      numberOfUsers: num(values.numberOfUsers) ?? 0,
      adoptionPercentage: values.adoptionPercentage === '' ? null : num(values.adoptionPercentage),
      comment: values.comment,
    });
  };

  return (
    <form className="card form" onSubmit={submit}>
      <h3>Completion feedback</h3>
      <p className="muted">Record actual outcomes after completion. Original assessment estimates are preserved.</p>
      <div className="grid-3">
        <Field label="Actual time saved (hours)" name="actualTimeSavedHours" type="number" step="any" min={0}
               value={values.actualTimeSavedHours} onChange={onChange} />
        <Field label="Actual cost saved (INR)" name="actualCostSavedInr" type="number" step="any" min={0}
               value={values.actualCostSavedInr} onChange={onChange} />
        <Field label="Number of users" name="numberOfUsers" type="number" min={0}
               value={values.numberOfUsers} onChange={onChange} />
      </div>
      <Field label="Adoption (%)" name="adoptionPercentage" type="number" step="any" min={0} max={100}
             value={values.adoptionPercentage} onChange={onChange} hint="0 to 100" />
      <Field as="textarea" label="Outcome summary / lessons learned" name="comment" rows={3}
             value={values.comment} onChange={onChange} />
      <button type="submit" disabled={busy}>Save feedback</button>
    </form>
  );
}
