import { useState, useEffect } from 'react';

export function useLoad(load) {
  const [attempt, retry] = useState(0);
  const [result, setResult] = useState({});
  useEffect(() => {
    let active = true;
    load()
      .then((data) => {
        if (active) setResult({ data, load, attempt });
      })
      .catch(() => {
        if (active) setResult({ failed: true, load, attempt });
      });
    return () => {
      active = false;
    };
  }, [load, attempt]);
  const loading = result.load !== load || result.attempt !== attempt;
  return { ...(loading ? {} : result), loading, retry: () => retry((i) => i + 1) };
}
