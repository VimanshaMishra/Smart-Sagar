import { useEffect, useState } from 'react';
import { getAllZones, getZonesByType, searchZones } from '../api/zoneApi';

function FishingZones() {
  const [zones, setZones] = useState([]);
  const [loading, setLoading] = useState(true);
  const [activeFilter, setActiveFilter] = useState('ALL');
  const [searchTerm, setSearchTerm] = useState('');

  // Jab component load ho, sab zones laao
  useEffect(() => {
    let active = true;
    getAllZones().then(rows => { if (active) setZones(rows); })
      .catch(() => { if (active) setZones([]); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, []);

  const loadAllZones = async () => {
    setLoading(true);
    try {
      const data = await getAllZones();
      setZones(data);
      setActiveFilter('ALL');
    } catch (err) {
      console.error('Error fetching zones:', err);
    }
    setLoading(false);
  };

  const handleFilterClick = async (type) => {
    setLoading(true);
    try {
      if (type === 'ALL') {
        const data = await getAllZones();
        setZones(data);
      } else {
        const data = await getZonesByType(type);
        setZones(data);
      }
      setActiveFilter(type);
    } catch (err) {
      console.error('Error filtering zones:', err);
    }
    setLoading(false);
  };

  const handleSearch = async () => {
    if (!searchTerm.trim()) {
      loadAllZones();
      return;
    }
    setLoading(true);
    try {
      const data = await searchZones(searchTerm);
      setZones(data);
    } catch (err) {
      console.error('Error searching zones:', err);
    }
    setLoading(false);
  };

  // Zone type ke hisaab se color decide karega
  const getZoneColor = (type) => {
    if (type === 'SAFE') return '#2ecc71';
    if (type === 'RESTRICTED') return '#f39c12';
    if (type === 'DANGEROUS') return '#e74c3c';
    return '#ccc';
  };

  return (
    <div className="zones-container">
      <h1>Fishing zones</h1>
      <p>Sample boundaries for geofencing demonstrations. Do not use for navigation.</p>

      {/* Filter Buttons */}
      <div className="filter-bar">
        <button
          className={activeFilter === 'ALL' ? 'filter-btn active' : 'filter-btn'}
          onClick={() => handleFilterClick('ALL')}
        >
          Show All
        </button>
        <button
          className={activeFilter === 'SAFE' ? 'filter-btn active' : 'filter-btn'}
          onClick={() => handleFilterClick('SAFE')}
        >
          Safe Only
        </button>
        <button
          className={activeFilter === 'RESTRICTED' ? 'filter-btn active' : 'filter-btn'}
          onClick={() => handleFilterClick('RESTRICTED')}
        >
          Restricted Only
        </button>
        <button
          className={activeFilter === 'DANGEROUS' ? 'filter-btn active' : 'filter-btn'}
          onClick={() => handleFilterClick('DANGEROUS')}
        >
          Danger Only
        </button>
      </div>

      {/* Search Bar */}
      <div className="search-bar">
        <input
          type="text"
          placeholder="Search zone name..."
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
          onKeyDown={(e) => e.key === 'Enter' && handleSearch()}
        />
        <button onClick={handleSearch}>Search</button>
      </div>

      {/* Zone Cards */}
      {loading ? (
        <p>Loading zones...</p>
      ) : zones.length === 0 ? (
        <p>No zones found.</p>
      ) : (
        <div className="zone-grid">
          {zones.map((zone) => (
            <div
              className="zone-card"
              key={zone.id}
              style={{ borderLeft: `5px solid ${getZoneColor(zone.zoneType)}` }}
            >
              <h3>{zone.zoneName}</h3>
              <p className="zone-type" style={{ color: getZoneColor(zone.zoneType) }}>
                {zone.zoneType}
              </p>
              <p>Risk Score: <strong>{zone.riskScore}/100</strong></p>
              <p>Best Window: <strong>{zone.bestWindow}</strong></p>
              <p className="coords">
                {zone.minLat}, {zone.minLng} → {zone.maxLat}, {zone.maxLng}
              </p>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

export default FishingZones;