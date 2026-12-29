import { useMemo, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { getAllZones } from '../api/zoneApi';
import { useLoad } from '../useLoad';
import ZoneMap from '../components/ZoneMap';
import Load from '../components/Load';

function Explorer({ zones }) {
  const [params, setParams] = useSearchParams();
  const [type, filter] = useState('');
  const [name, search] = useState('');
  const rows = useMemo(
    () =>
      zones.filter(
        (z) =>
          (!type || type === z.zoneType) && z.zoneName.toLowerCase().includes(name.trim().toLowerCase()),
      ),
    [zones, type, name],
  );
  const chosen = rows.find((z) => String(z.id) === params.get('id'));
  function reset() {
    setParams({}, { replace: true });
    filter('');
    search('');
  }
  return (
    <div className="columns">
      <div className="panel pad">
        <div className="bar">
          <h2>{rows.length} zones</h2>
          <button onClick={reset} className="subtle">
            Reset view
          </button>
        </div>
        <input
          aria-label="Search zones"
          type="search"
          placeholder="Search by name"
          value={name}
          onChange={(e) => search(e.target.value)}
        />
        <select aria-label="Zone category" value={type} onChange={(e) => filter(e.target.value)}>
          <option value="">All categories</option>
          {['SAFE', 'RESTRICTED', 'DANGEROUS'].map((t) => (
            <option value={t} key={t}>
              {t}
            </option>
          ))}
        </select>
        {!rows.length && <p>No zones match these filters.</p>}
        <div className="zone-list">
          {rows.map((z) => (
            <button
              className="entry"
              key={z.id}
              aria-pressed={chosen === z}
              onClick={() => setParams(chosen === z ? {} : { id: z.id }, { replace: true })}
            >
              {z.zoneName}
              <small>
                {z.zoneType} · Risk score {z.riskScore}/100
              </small>
              {z.bestWindow !== 'N/A' && <small>{z.bestWindow}</small>}
            </button>
          ))}
        </div>
      </div>
      <section className="panel map-panel">
        <ZoneMap zones={rows} chosen={chosen} />
      </section>
    </div>
  );
}

export default function FishingZones() {
  const query = useLoad(getAllZones);
  return (
    <>
      <h1>Fishing zones</h1>
      <p>Select a zone to see its approximate bounds. Sample data for training only.</p>
      <Load query={query} name="zones">
        {(zones) => <Explorer zones={zones} />}
      </Load>
    </>
  );
}
