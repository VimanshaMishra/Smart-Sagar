import { useState, useEffect } from 'react';

export function useLoad(load, refreshMs) {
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
    const timer = refreshMs ? setInterval(() => retry((i) => i + 1), refreshMs) : null;
    return () => {
      clearInterval(timer);
      active = false;
    };
  }, [load, attempt, refreshMs]);
  const loading = result.load !== load || result.attempt !== attempt;
  return { ...(loading ? {} : result), loading, retry: () => retry((i) => i + 1) };
}
