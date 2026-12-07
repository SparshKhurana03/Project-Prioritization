import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { createProject } from '../api/projects.js';
import ErrorBanner from '../components/ErrorBanner.jsx';
import Field, { EnumSelect } from '../components/Field.jsx';
import { useForm } from '../components/workflow/useForm.js';
import { label } from '../format.js';

const BUSINESS_UNITS = ['MOTOR', 'DRIVELINE', 'SENSORS', 'RAILWAYS'];
const REQUIRED_FOR = ['CORPORATE_OFFICE', 'PLANT_OT'];
const REQUEST_TYPES = ['NEW_APPLICATION', 'AUTOMATION', 'SECURITY_HARDENING', 'AI_ML_ANALYSIS'];
const SPONSOR_TYPES = ['DEPARTMENT_HOD', 'BUSINESS_UNIT_HEAD', 'PLANT_HEAD', 'FUNCTION_HEAD', 'CXO'];
const BENEFIT_TYPES = ['TIME_SAVING', 'COST_SAVING'];
const MAX_WORDS = 500;
const wordCount = (s) => (s.trim() ? s.trim().split(/\s+/).length : 0);

export default function NewProjectPage() {
  const navigate = useNavigate();
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  const { values, setValues, onChange } = useForm({
    requesterName: '', businessUnit: '', department: '', requiredFor: '', requestType: '',
    requirementsSummary: '', requiredBy: '', sponsorType: '', sponsorName: '', benefits: [],
  });

  const toggleBenefit = (b) =>
    setValues((v) => ({ ...v, benefits: v.benefits.includes(b) ? v.benefits.filter((x) => x !== b) : [...v.benefits, b] }));

  const save = async (e) => {
    e.preventDefault();
    setBusy(true);
    setError(null);
    const blankToNull = Object.fromEntries(Object.entries(values).map(([k, v]) => [k, v === '' ? null : v]));
    try {
      const created = await createProject(blankToNull);
      navigate(`/projects/${created.id}`);
    } catch (err) {
      setError(err);
    } finally {
      setBusy(false);
    }
  };

  const words = wordCount(values.requirementsSummary);

  return (
    <form className="card form narrow" onSubmit={save}>
      <h1>New project request</h1>
      <p className="muted">The request is saved as a draft. Submit it from the project page when it is ready.</p>
      <ErrorBanner error={error} />

      <div className="grid-2">
        <Field label="Requester name" name="requesterName" value={values.requesterName} onChange={onChange} />
        <Field label="Department" name="department" value={values.department} onChange={onChange} />
        <EnumSelect label="Business unit" name="businessUnit" value={values.businessUnit} onChange={onChange} options={BUSINESS_UNITS} />
        <EnumSelect label="Required for" name="requiredFor" value={values.requiredFor} onChange={onChange} options={REQUIRED_FOR} />
        <EnumSelect label="Request type" name="requestType" value={values.requestType} onChange={onChange} options={REQUEST_TYPES} />
        <Field label="Required by" name="requiredBy" type="date" value={values.requiredBy} onChange={onChange} />
        <EnumSelect label="Sponsor type" name="sponsorType" value={values.sponsorType} onChange={onChange} options={SPONSOR_TYPES} />
        <Field label="Sponsor name" name="sponsorName" value={values.sponsorName} onChange={onChange} />
      </div>

      <Field as="textarea" label="Requirements summary" name="requirementsSummary" rows={5}
             value={values.requirementsSummary} onChange={onChange}
             hint={`${words} / ${MAX_WORDS} words`} aria-invalid={words > MAX_WORDS} />

      <fieldset className="field">
        <legend className="field-label">Expected benefits</legend>
        {BENEFIT_TYPES.map((b) => (
          <label key={b} className="checkbox">
            <input type="checkbox" checked={values.benefits.includes(b)} onChange={() => toggleBenefit(b)} /> {label(b)}
          </label>
        ))}
      </fieldset>

      <button type="submit" disabled={busy}>Save draft</button>
    </form>
  );
}
