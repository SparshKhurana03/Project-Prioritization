import Field from '../Field.jsx';
import { useForm } from './useForm.js';

/** One form, three decisions. Comment is required by the server for reject and rework. */
export default function DecisionForm({ allowed, busy, onDecide }) {
  const { values, onChange } = useForm({ decidedBy: '', comment: '' });
  const decide = (kind) => onDecide(kind, { decidedBy: values.decidedBy, comment: values.comment });

  return (
    <div className="card form">
      <h3>Decision</h3>
      <p className="muted">Scoring makes a request eligible for a decision. It never approves on its own.</p>
      <Field label="Decided by" name="decidedBy" value={values.decidedBy} onChange={onChange} />
      <Field as="textarea" label="Comment" name="comment" rows={2} value={values.comment} onChange={onChange}
             hint="Required to reject or request rework" />
      <div className="button-row">
        {allowed.has('approve') && <button disabled={busy} onClick={() => decide('approve')}>Approve</button>}
        {allowed.has('requestRework') && <button className="secondary" disabled={busy} onClick={() => decide('requestRework')}>Request rework</button>}
        {allowed.has('reject') && <button className="danger" disabled={busy} onClick={() => decide('reject')}>Reject</button>}
      </div>
    </div>
  );
}
