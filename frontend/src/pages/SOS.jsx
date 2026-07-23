import { useEffect, useState } from 'react';
import { startDistressProtocol, getAllStations } from '../api/sosApi';


function SOS() {
  const [incidentType, setIncidentType] = useState('VESSEL_DISTRESS');
  const [severity, setSeverity] = useState('HIGH');
  const [crewCount, setCrewCount] = useState(1);
  const [medicalAid, setMedicalAid] = useState(false);
  const [connectionType, setConnectionType] = useState('WIFI');

  const [stations, setStations] = useState([]);
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  // Fake location (Mumbai) - real app mein navigator.geolocation use hoga
  const currentLocation = { lat: 19.0760, lng: 72.8777 };

  useEffect(() => {
    loadStations();
  }, []);

  const loadStations = async () => {
    try {
      const data = await getAllStations();
      setStations(data);
    } catch (err) {
      console.error('Error loading stations:', err);
    }
  };

  const handleSOS = async () => {
    setError('');
    setLoading(true);
    setResult(null);

    try {
      const data = await startDistressProtocol({
        incidentType,
        severity,
        crewCount,
        needsMedicalAid: medicalAid,
        latitude: currentLocation.lat,
        longitude: currentLocation.lng,
        connectionType,
      });
      setResult(data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to send distress signal. Try again.');
    }
    setLoading(false);
     
  };

  return (
   
    <div className="sos-container">
      <div className="sos-header">
        <div className="sos-badge">SOS</div>
        <h1>Emergency Assistance</h1>
        <p>Fisherman Emergency Radio Station Locator</p>
      </div>

      <div className="sos-form">
        <h3>Emergency Control Panel</h3>

        <label>Incident Type:</label>
        <select value={incidentType} onChange={(e) => setIncidentType(e.target.value)}>
          <option value="VESSEL_DISTRESS">Vessel Distress</option>
          <option value="MEDICAL_EMERGENCY">Medical Emergency</option>
          <option value="FIRE_ONBOARD">Fire Onboard</option>
          <option value="COLLISION">Collision</option>
          <option value="MAN_OVERBOARD">Man Overboard</option>
          <option value="ENGINE_FAILURE">Engine Failure</option>
        </select>

        <label>Severity:</label>
        <select value={severity} onChange={(e) => setSeverity(e.target.value)}>
          <option value="LOW">Low</option>
          <option value="MODERATE">Moderate</option>
          <option value="HIGH">High</option>
          <option value="CRITICAL">Critical</option>
        </select>

        <label>Crew Count:</label>
        <input
          type="number"
          min="1"
          value={crewCount}
          onChange={(e) => setCrewCount(Number(e.target.value))}
        />

        <label className="checkbox-label">
          <input
            type="checkbox"
            checked={medicalAid}
            onChange={(e) => setMedicalAid(e.target.checked)}
          />
          Need Immediate Medical Aid
        </label>

        <label>Connection Type (Simulation):</label>
        <div className="connection-toggle">
          <button
            className={connectionType === 'WIFI' ? 'toggle-btn active' : 'toggle-btn'}
            onClick={() => setConnectionType('WIFI')}
          >
            📶 WiFi / Network
          </button>
          <button
            className={connectionType === 'SATELLITE' ? 'toggle-btn active' : 'toggle-btn'}
            onClick={() => setConnectionType('SATELLITE')}
          >
            🛰️ Satellite (No Network)
          </button>
        </div>

        <button className="sos-trigger-btn" onClick={handleSOS} disabled={loading}>
          {loading
            ? connectionType === 'SATELLITE'
              ? '🛰️ Establishing satellite link...'
              : '📡 Sending signal...'
            : '🆘 Start Distress Protocol'}
        </button>

        {error && <p className="error-text">{error}</p>}
      </div>

      {result && (
        <div className="sos-result">
          <h3>✅ {result.message}</h3>
          <p>Transmission Mode: <strong>{result.transmissionMode}</strong></p>
          <p>Signal Delay: <strong>{result.transmissionDelayMs}ms</strong></p>

          <div className="nearest-station-card">
            <h4>Nearest Coastal Radio Station</h4>
            <p className="station-name">{result.nearestStation.stationName}</p>
            <p>{result.nearestStation.callSign} — {result.nearestStation.frequencyKhz} kHz</p>
            <p>Distance: {result.nearestStation.distanceKm} km</p>
            <p>Signal: {result.nearestStation.signalQuality}</p>
          </div>
        </div>
      )}

      <div className="all-stations-section">
        <h3>All Indian Coastal Radio Stations ({stations.length} stations)</h3>
        <div className="stations-grid">
          {stations.map((station) => (
            <div className="station-card" key={station.id}>
              <p><strong>{station.stationName}</strong></p>
              <p>{station.callSign} — {station.frequencyKhz} kHz</p>
              <p className={`signal-${station.signalQuality.toLowerCase()}`}>
                {station.signalQuality}
              </p>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

export default SOS;