import { useEffect, useMemo } from 'react';
import { Link } from 'react-router-dom';
import { MapContainer, TileLayer, Polyline, CircleMarker, Popup, useMap } from 'react-leaflet';
import 'leaflet/dist/leaflet.css';
import { feedDate, readingTime } from '../ports';

function Fit({ features, chosen }) {
  const map = useMap();
  useEffect(() => {
    function fit() {
      const visible = chosen ? features.filter((f) => f.id === chosen.id) : features;
      if (visible.length)
        map.fitBounds(
          visible.flatMap((f) => f.paths.flat()),
          { padding: [28, 28], maxZoom: 11, animate: false },
        );
    }
    fit();
    map.on('resize', fit);
    return () => {
      map.off('resize', fit);
    };
  }, [map, features, chosen]);
  return null;
}

export default function ZoneMap({ zones, report, chosen }) {
  const features = useMemo(
    () =>
      zones.map((z) => {
        const paths = z.lines.map((line) => line.map(([lng, lat]) => [lat, lng]));
        return { ...z, paths, center: paths[0][Math.floor(paths[0].length / 2)] };
      }),
    [zones],
  );
  return (
    <>
      {features.length ? (
        <div className="zone-map">
          <MapContainer
            center={[15, 78]}
            zoom={5}
            minZoom={3}
            maxZoom={14}
            zoomSnap={0.25}
            scrollWheelZoom={false}
          >
            <TileLayer
              url="https://tile.openstreetmap.org/{z}/{x}/{y}.png"
              attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
            />
            <Fit features={features} chosen={chosen} />
            {features.map((f) => (
              <Polyline
                key={f.id}
                positions={f.paths}
                pathOptions={{
                  weight: chosen?.id === f.id ? 5 : 3,
                  color: chosen?.id === f.id ? '#c7520d' : '#00597c',
                }}
              >
                <Popup>
                  {f.region} · {f.id} <br />
                  INCOIS potential fishing zone
                </Popup>
              </Polyline>
            ))}
            {features.map((f) => (
              <CircleMarker
                key={f.id}
                center={f.center}
                radius={chosen?.id === f.id ? 7 : 5}
                pathOptions={{
                  color: '#fff',
                  weight: 1.3,
                  fillColor: chosen?.id === f.id ? '#dc5806' : '#007671',
                  fillOpacity: 1,
                }}
              >
                <Popup>
                  <strong>{f.region}</strong>
                  <br />
                  INCOIS · {f.id}
                  <Link to={'/fishing-zones?id=' + f.id}>Inspect zone →</Link>
                </Popup>
              </CircleMarker>
            ))}
          </MapContainer>
        </div>
      ) : (
        <p className="placeholder">
          {report.items.length
            ? 'No zones match your filters.'
            : 'No recent fishing advisory available.'}
        </p>
      )}
      <div className="legend">
        <a href="https://incois.gov.in/MarineFisheries/PfzWebGis" target="_blank" rel="noreferrer">
          INCOIS ↗
        </a>
        {report.date && <span>Issued {feedDate(report.date)}</span>}
        <small>Checked {readingTime(report.checkedAt)}</small>
      </div>
    </>
  );
}
