import { useState } from 'react';
import { MapContainer, TileLayer, Marker, Popup, useMapEvents } from 'react-leaflet';
import 'leaflet/dist/leaflet.css';
import L from 'leaflet';
import { getWeatherByCoords } from '../api/weatherApi';

// Fix: Leaflet ke default marker icons Vite ke saath kabhi load nahi hote,
// isliye manually inhe set karna padta hai
delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon-2x.png',
  iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
  shadowUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
});

// Ye ek chhota "helper" component hai jo map ke click events sunta hai
function ClickHandler({ onLocationClick }) {
  useMapEvents({
    click: (e) => {
      onLocationClick(e.latlng.lat, e.latlng.lng);
    },
  });
  return null; // Ye kuch render nahi karta, sirf events sunta hai
}

function MarineWeather() {
  const [clickedPoints, setClickedPoints] = useState([]);
  const [loading, setLoading] = useState(false);

  const [error, setError] = useState('');

  const handleMapClick = async (lat, lng) => {
    setError('');
    setLoading(true);
    try {
      const weatherData = await getWeatherByCoords(lat, lng);
      setClickedPoints((prev) => [...prev, weatherData]);
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to retrieve weather. Please try again.');
    }
    setLoading(false);
  };

  return (
    <div className="weather-container">
      <h1>Marine Weather Storm Detector</h1>
      <p>Select a point to see Open-Meteo weather. Wind thresholds are illustrative.</p>

      {error && <p role="alert">{error}</p>}
      <div className="weather-layout">
        {/* Map Section */}
        <div className="map-wrapper">
          <MapContainer
            center={[15.0, 76.0]}   // India ka center-ish point
            zoom={5}
            style={{ height: '500px', width: '100%', borderRadius: '10px' }}
          >
            <TileLayer
              url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
              attribution='&copy; OpenStreetMap contributors'
            />
            <ClickHandler onLocationClick={handleMapClick} />

            {clickedPoints.map((point, index) => (
              <Marker key={index} position={[point.latitude, point.longitude]}>
                <Popup>
                  <strong>{point.condition}</strong><br />
                  Temp: {point.temperature}°C<br />
                  Wind: {point.windSpeed} km/h<br />
                  Risk: {point.riskLevel}
                  {point.stormAlert && <><br /><span style={{color: 'red'}}>⚠️ Storm Alert!</span></>}
                </Popup>
              </Marker>
            ))}
          </MapContainer>
        </div>

        {/* Sidebar - Clicked Locations List */}
        <div className="clicked-locations">
          <h3>Clicked Locations</h3>
          {loading && <p>Loading weather data...</p>}
          {clickedPoints.length === 0 && !loading && (
            <p>Click on the map to see weather data here</p>
          )}
          {clickedPoints.map((point, index) => (
            <div className="weather-card" key={index}>
              <p className="coords">
                {point.latitude.toFixed(2)}, {point.longitude.toFixed(2)}
              </p>
              <p>{new Date(point.observedAt).toLocaleString()}</p>
              <p><strong>{point.temperature}°C</strong> - {point.condition}</p>
              <p>Wind: {point.windSpeed} km/h</p>
              <p className={`risk-badge risk-${point.riskLevel.toLowerCase()}`}>
                {point.riskLevel} Risk
              </p>
              {point.stormAlert && <p className="storm-alert">⚠️ Storm Alert</p>}
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

export default MarineWeather;