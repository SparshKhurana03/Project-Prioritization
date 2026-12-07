/** Labelled form control. Pass `as="textarea"` or `as="select"` with children for options. */
export default function Field({ label, as = 'input', hint, children, ...props }) {
  const Control = as;
  const id = props.id || props.name;
  return (
    <div className="field">
      <label className="field-label" htmlFor={id}>{label}</label>
      <Control id={id} {...props}>
        {children}
      </Control>
      {hint && <span className="field-hint">{hint}</span>}
    </div>
  );
}

export function EnumSelect({ label, name, value, onChange, options = [], placeholder = 'Select…', ...rest }) {
  return (
    <Field as="select" label={label} name={name} value={value ?? ''} onChange={onChange} {...rest}>
      <option value="">{placeholder}</option>
      {options.map((o) => (
        <option key={o} value={o}>
          {o.toLowerCase().replace(/_/g, ' ')}
        </option>
      ))}
    </Field>
  );
}
