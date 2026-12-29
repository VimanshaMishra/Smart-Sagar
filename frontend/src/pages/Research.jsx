import { useState, useCallback } from 'react';
import { Fish, Shell, Shrimp, Waves } from 'lucide-react';
import { getSpecies } from '../api/speciesApi';
import { useLoad } from '../useLoad';
import Load from '../components/Load';

const groups = { Fish, Crustacean: Shrimp, Mollusk: Shell, Mammal: Waves };
export default function Research() {
  const [page, setPage] = useState(0);
  const [type, setType] = useState('');
  const query = useLoad(useCallback(() => getSpecies(page, 6, type.toUpperCase()), [page, type]));
  return (
    <>
      <div className="page-head">
        <h1>Marine species</h1>
      </div>
      <div className="filters">
        {['', ...Object.keys(groups)].map((t) => (
          <button
            key={t}
            aria-pressed={t === type}
            onClick={() => {
              setType(t);
              setPage(0);
            }}
          >
            {t || 'All species'}
          </button>
        ))}
      </div>
      <Load query={query} name="species">
        {(data) => (
          <>
            <p>
              {data.uniqueSpeciesCount} unique species · {data.totalRecords} records · Average depth{' '}
              {data.avgDepth} m
            </p>
            {!data.species.length && <p>No matching records.</p>}
            <section className="catalog">
              {data.species.map((s) => {
                const Icon =
                  Object.entries(groups).find(([name]) => name.toUpperCase() === s.speciesType)?.[1] ||
                  Waves;
                return (
                  <article key={s.id} className="panel pad">
                    <h2>
                      <Icon />
                      {s.commonName}
                    </h2>
                    <p>
                      <em>{s.scientificName}</em>
                    </p>
                    <span className="badge">{s.speciesType}</span>
                    <p>
                      {s.region} · {s.depthMeters} m deep
                    </p>
                  </article>
                );
              })}
            </section>
            {data.totalPages > 1 && (
              <div className="pagination">
                <button disabled={!page} onClick={() => setPage(page - 1)}>
                  Previous
                </button>
                {page + 1} / {data.totalPages}
                <button disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>
                  Next
                </button>
              </div>
            )}
          </>
        )}
      </Load>
    </>
  );
}
