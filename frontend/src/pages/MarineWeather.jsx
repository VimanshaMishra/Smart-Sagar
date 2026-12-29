import { useCallback, useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { MapContainer, TileLayer, CircleMarker, Tooltip, useMapEvents } from 'react-leaflet';
import { getWeatherByCoords } from '../api/weatherApi';
import { useLoad } from '../useLoad';
import { ports } from '../ports';
import Conditions from '../components/Conditions';
import Load from '../components/Load';

function Target({ points, onPick }) {
  const map = useMapEvents({
    click: ({ latlng }) => {
      if (Math.abs(latlng.lat) <= 90) onPick(latlng.wrap());
    },
  });
  useEffect(() => {
    map.fitBounds(
      points.map((p) => [p.lat, p.lng]),
      { padding: [45, 50], maxZoom: 7 },
    );
  }, [map, points]);
  return null;
}

function Reading({ point, index }) {
  const query = useLoad(useCallback(() => getWeatherByCoords(point.lat, point.lng), [point]));
  return (
    <article className="reading">
      <h2>
        {index + 1} · {point.name || 'Map point'}
      </h2>
      <small>
        {point.lat.toFixed(3)}, {point.lng.toFixed(3)}
      </small>
      <Load query={query} name="weather">
        {(r) => (
          <>
            <Conditions reading={r} />
            <small>{r.source}</small>
          </>
        )}
      </Load>
    </article>
  );
}

export default function MarineWeather() {
  const [params] = useSearchParams();
  const [points, setPoints] = useState(() => [
    ports.find((p) => p.name === params.get('port')) || ports[0],
  ]);
  const current = points[0];
  function pick(point) {
    setPoints((old) =>
      [point, ...old.filter((p) => p.lat !== point.lat || p.lng !== point.lng)].slice(0, 3),
    );
  }
  return (
    <>
      <h1>Marine weather</h1>
      <p>
        Choose a port or tap the map to compare up to three locations. Check official forecasts before
        travel.
      </p>
      <div className="columns">
        <section className="panel pad">
          <label>
            Coastal location
            <select
              value={current.name || ''}
              onChange={(e) => pick(ports.find((p) => p.name === e.target.value))}
            >
              <option value="" disabled>
                Map point
              </option>
              {ports.map((p) => (
                <option key={p.name}>{p.name}</option>
              ))}
            </select>
          </label>
          {points.length > 1 && (
            <button className="subtle" onClick={() => setPoints([current])}>
              Clear previous locations
            </button>
          )}
          <div className="readings">
            {points.map((p, i) => (
              <Reading key={p.lat + ',' + p.lng} point={p} index={i} />
            ))}
          </div>
        </section>
        <div className="panel zone-map">
          <MapContainer center={current} zoom={6} minZoom={3} scrollWheelZoom={false}>
            <TileLayer
              url="https://tile.openstreetmap.org/{z}/{x}/{y}.png"
              attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
            />
            <Target points={points} onPick={pick} />
            {points.map((p, i) => (
              <CircleMarker
                key={i}
                center={p}
                radius={11}
                color="#fff"
                fillColor={i ? '#203754' : '#008782'}
                fillOpacity={1}
              >
                <Tooltip key={i + String(p.lat) + p.lng} permanent direction="top">
                  {i + 1} · {p.name || 'Map point'}
                </Tooltip>
              </CircleMarker>
            ))}
          </MapContainer>
        </div>
      </div>
    </>
  );
}
