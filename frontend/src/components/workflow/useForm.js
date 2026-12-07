import { useState } from 'react';

/** Minimal controlled-form state: values, a change handler for inputs, and a reset. */
export function useForm(initial) {
  const [values, setValues] = useState(initial);
  const onChange = (e) => {
    const { name, value, type, checked } = e.target;
    setValues((v) => ({ ...v, [name]: type === 'checkbox' ? checked : value }));
  };
  return { values, setValues, onChange, reset: () => setValues(initial) };
}

/** '' -> null, otherwise Number. Keeps empty optional numeric fields out of the payload. */
export const num = (v) => (v === '' || v === null || v === undefined ? null : Number(v));
