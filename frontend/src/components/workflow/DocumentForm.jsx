import Field from '../Field.jsx';
import { num, useForm } from './useForm.js';

export default function DocumentForm({ busy, onSubmit }) {
  const { values, onChange } = useForm({ documentId: '', fileName: '', location: '', version: 1, approvedBy: '' });
  const submit = (e) => {
    e.preventDefault();
    onSubmit({ ...values, version: num(values.version) });
  };
  return (
    <form className="card form" onSubmit={submit}>
      <h3>Attach formal requirements document (BRD)</h3>
      <div className="grid-3">
        <Field label="Document ID" name="documentId" value={values.documentId} onChange={onChange} />
        <Field label="File name" name="fileName" value={values.fileName} onChange={onChange} hint=".docx or .pdf" />
        <Field label="Version" name="version" type="number" min={1} value={values.version} onChange={onChange} />
      </div>
      <Field label="Location (URI or path)" name="location" value={values.location} onChange={onChange} />
      <Field label="Approved by" name="approvedBy" value={values.approvedBy} onChange={onChange} />
      <button type="submit" disabled={busy}>Attach document</button>
    </form>
  );
}
