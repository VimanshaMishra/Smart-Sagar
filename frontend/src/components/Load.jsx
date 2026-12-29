import { RefreshCw } from 'lucide-react';
export default function Load({ query, name, children }) {
  if (query.loading)
    return (
      <div className="placeholder" role="status">
        Loading {name}…
      </div>
    );
  if (query.failed)
    return (
      <div className="placeholder" role="alert">
        Couldn’t load {name}.
        <button className="subtle" onClick={query.retry}>
          <RefreshCw />
          Retry
        </button>
      </div>
    );
  return children(query.data);
}
