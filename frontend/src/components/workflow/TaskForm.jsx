import Field from '../Field.jsx';
import { num, useForm } from './useForm.js';

export default function TaskForm({ busy, onSubmit }) {
  const initial = { title: '', details: '', estimatedDays: 1, dueDate: '' };
  const { values, onChange, reset } = useForm(initial);
  const submit = async (e) => {
    e.preventDefault();
    const ok = await onSubmit({ ...values, estimatedDays: num(values.estimatedDays), dueDate: values.dueDate || null });
    if (ok) reset();
  };
  return (
    <form className="card form" onSubmit={submit}>
      <h3>Add task</h3>
      <div className="grid-3">
        <Field label="Title" name="title" value={values.title} onChange={onChange} />
        <Field label="Estimated days" name="estimatedDays" type="number" min={1} value={values.estimatedDays} onChange={onChange} />
        <Field label="Due date" name="dueDate" type="date" value={values.dueDate} onChange={onChange} />
      </div>
      <Field as="textarea" label="Details (optional)" name="details" rows={2} value={values.details} onChange={onChange} />
      <button type="submit" disabled={busy}>Add task</button>
    </form>
  );
}
