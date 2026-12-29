import { useMemo, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { getAllZones } from '../api/zoneApi';
import { useLoad } from '../useLoad';
import ZoneMap from '../components/ZoneMap';
import Load from '../components/Load';

function Explorer({ report }) {
  const [params, setParams] = useSearchParams();
  const [region, setRegion] = useState('');
  const rows = useMemo(
    () => report.items.filter((z) => !region || z.region === region),
    [report, region],
  );
  const chosen = rows.find((z) => z.id === params.get('id'));
  function filter(value) {
    setParams({}, { replace: true });
    setRegion(value);
  }
  return (
    <div className="columns">
      <div className="panel pad">
        <div className="bar">
          <h2>{rows.length} potential zones</h2>
          <button className="subtle" onClick={() => filter('')}>
            Reset
          </button>
        </div>
        <select aria-label="Coastal sector" value={region} onChange={(e) => filter(e.target.value)}>
          <option value="">All coastal sectors</option>
          {[...new Set(report.items.map((z) => z.region))].sort().map((r) => (
            <option key={r}>{r}</option>
          ))}
        </select>
        <div className="zone-list">
          {rows.map((z) => (
            <button
              key={z.id}
              className="entry"
              aria-pressed={chosen === z}
              onClick={() => setParams(chosen === z ? {} : { id: z.id }, { replace: true })}
            >
              {z.region} <small>INCOIS zone {z.id}</small>
            </button>
          ))}
        </div>
      </div>
      <section className="panel map-panel">
        <ZoneMap zones={rows} report={report} chosen={chosen} />
      </section>
    </div>
  );
}

export default function FishingZones() {
  const query = useLoad(getAllZones, 900000);
  return (
    <>
      <h1>Fishing zones</h1>
      <p>
        INCOIS lines show where fish may gather. Select a sector or zone to zoom in. Check current
        restrictions and official warnings before departure.
      </p>
      <Load query={query} name="INCOIS advisories">
        {(report) => <Explorer report={report} />}
      </Load>
    </>
  );
}
