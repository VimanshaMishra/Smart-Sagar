import { useEffect, useState } from 'react';
import { getMarketPrices, getOceanIntelligence } from '../api/marketApi';

function Home() {
  const [prices, setPrices] = useState([]);
  const [ocean, setOcean] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([getMarketPrices(), getOceanIntelligence()])
      .then(([priceData, oceanData]) => {
        setPrices(priceData);
        setOcean(oceanData);
        setLoading(false);
      })
      .catch((err) => {
        console.error('Error fetching home data:', err);
        setLoading(false);
      });
  }, []);

  return (
    <div className="home-container">
      <h1>Welcome back to Smart Sagar</h1>

      {/* Ocean Intelligence Snapshot */}
      <section className="ocean-section">
        <h2>Ocean Intelligence Snapshot</h2>
        {ocean ? (
          <div className="ocean-grid">
            <div className="ocean-card">
              <p className="ocean-label">Catch Forecast Score</p>
              <p className="ocean-value">{ocean.catchForecastScore}/100</p>
            </div>
            <div className="ocean-card">
              <p className="ocean-label">High-Value Catch Index</p>
              <p className="ocean-value">{ocean.highValueCatchIndex}/100</p>
            </div>
            <div className="ocean-card">
              <p className="ocean-label">Fuel Risk Score</p>
              <p className="ocean-value">{ocean.fuelRiskScore}</p>
            </div>
            <div className="ocean-card">
              <p className="ocean-label">Recommended Departure</p>
              <p className="ocean-value">{ocean.recommendedDeparture}</p>
            </div>
          </div>
        ) : (
          <p>Loading ocean data...</p>
        )}
      </section>

      {/* Market Value */}
      <section className="market-section">
        <h2>Market Value</h2>
        {loading ? (
          <p>Loading prices...</p>
        ) : (
          <div className="price-grid">
            {prices.map((item) => (
              <div className="price-card" key={item.id}>
                <p className="fish-name">{item.fishName}</p>
                <p className="fish-price">
                  ₹{item.minPrice} - ₹{item.maxPrice}
                </p>
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}

export default Home;