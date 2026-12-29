import { useEffect } from 'react';
import { Link } from 'react-router-dom';
import { MapContainer, TileLayer, Marker, Popup, Rectangle, useMap } from 'react-leaflet';
import { divIcon, latLngBounds } from 'leaflet';
import 'leaflet/dist/leaflet.css';

const colors = { SAFE: '#099b72', RESTRICTED: '#e79b16', DANGEROUS: '#e4504d' };
function Fit({ zones, chosen }) {
  const map = useMap();
  useEffect(() => {
    function fit() {
      if (chosen) {
        map.setView([(chosen.minLat + chosen.maxLat) / 2, (chosen.minLng + chosen.maxLng) / 2], 9);
      } else if (zones.length) {
        const bounds = latLngBounds(
          zones.flatMap((z) => [
            [z.minLat, z.minLng],
            [z.maxLat, z.maxLng],
          ]),
        );
        map.fitBounds(bounds, {
          paddingTopLeft: [42, 46],
          paddingBottomRight: [42, 32],
          maxZoom: 8,
          animate: false,
        });
      }
    }
    fit();
    map.on('resize', fit);
    return () => {
      map.off('resize', fit);
    };
  }, [map, chosen, zones]);
  return null;
}

export default function ZoneMap({ zones, chosen, compact }) {
  return (
    <>
      <div className="zone-map">
        <MapContainer
          center={[18, 75]}
          zoom={5}
          minZoom={3}
          maxZoom={13}
          zoomSnap={0.25}
          scrollWheelZoom={false}
        >
          <TileLayer
            url="https://tile.openstreetmap.org/{z}/{x}/{y}.png"
            attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
          />
          <Fit zones={zones} chosen={chosen} />
          {zones.map((z) => {
            const color = colors[z.zoneType];
            const marker = divIcon({
              className: 'zone-pin',
              html: '<span style="background:' + color + '"></span>',
              iconSize: [28, 34],
              iconAnchor: [14, 33],
              popupAnchor: [0, -31],
            });
            return (
              <Marker
                key={z.id}
                alt={z.zoneName}
                title={z.zoneName}
                position={[(z.minLat + z.maxLat) / 2, (z.minLng + z.maxLng) / 2]}
                icon={marker}
              >
                <Popup>
                  <strong>{z.zoneName}</strong>
                  <br />
                  Sample risk score · {z.riskScore}/100
                  <br />
                  {compact && <Link to={'/fishing-zones?id=' + z.id}>Inspect zone →</Link>}
                </Popup>
              </Marker>
            );
          })}
          {chosen && (
            <Rectangle
              bounds={[
                [chosen.minLat, chosen.minLng],
                [chosen.maxLat, chosen.maxLng],
              ]}
              pathOptions={{
                weight: 2,
                color: colors[chosen.zoneType],
                fillOpacity: 0.18,
                dashArray: '5 4',
              }}
            />
          )}
        </MapContainer>
      </div>
      <div className="legend">
        {Object.entries(colors).map(([type, color]) => (
          <span key={type}>
            <i style={{ background: color }} />
            {type.toLowerCase()}
          </span>
        ))}
        <small>Sample zones</small>
      </div>
    </>
  );
}
