import { useEffect, useState } from 'react';
import { getReferenceData } from '../api/projects.js';

let cache = null;

/** Enum values and scoring weights from the backend, fetched once per page load. */
export function useReferenceData() {
  const [data, setData] = useState(cache);
  const [error, setError] = useState(null);

  useEffect(() => {
    if (cache) return;
    getReferenceData()
      .then((d) => {
        cache = d;
        setData(d);
      })
      .catch(setError);
  }, []);

  return { data, error };
}
