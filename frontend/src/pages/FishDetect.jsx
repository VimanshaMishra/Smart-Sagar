import { useEffect, useState } from 'react';
import { predictFishPopulation, getRecentPredictions } from '../api/fishApi';

const SAMPLE_SPECIES = ['Atlantic Cod', 'Bombay Duck', 'Hilsa', 'Pomfret', 'Mackerel'];

function FishDetect() {
  const [speciesName, setSpeciesName] = useState('');
  const [years, setYears] = useState(10);
  const [confidence, setConfidence] = useState(70);
  const [result, setResult] = useState(null);
  const [recentPredictions, setRecentPredictions] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    loadRecentPredictions();
  }, []);

  const loadRecentPredictions = async () => {
    try {
      const data = await getRecentPredictions();
      setRecentPredictions(data);
    } catch (err) {
      console.error('Error loading predictions:', err);
    }
  };

  const handlePredict = async () => {
    setError('');

    if (!speciesName.trim()) {
      setError('Please enter a fish species name');
      return;
    }

    setLoading(true);
    try {
      const data = await predictFishPopulation({
        speciesName,
        yearsToPredict: years,
        confidenceWeight: confidence,
      });
      setResult(data);
      loadRecentPredictions();
    } catch (err) {
      setError(err.response?.data?.message || 'Something went wrong. Please try again.');
    }
    setLoading(false);
  };

  const handleRandomSpecies = () => {
    const random = SAMPLE_SPECIES[Math.floor(Math.random() * SAMPLE_SPECIES.length)];
    setSpeciesName(random);
  };

  const handleClear = () => {
    setSpeciesName('');
    setYears(10);
    setConfidence(70);
    setResult(null);
    setError('');
  };

  const getRiskColor = (risk) => {
    if (risk === 'Low') return '#2ecc71';
    if (risk === 'Moderate') return '#f39c12';
    if (risk === 'High') return '#e67e22';
    return '#e74c3c';
  };

  return (
    <div className="predictor-container">
      <h1>🐟 Fish Population & Extinction Predictor</h1>
      <p>Predict fish populations and extinction risks to promote sustainable fishing</p>

      <div className="predictor-form">
        <label>Fish Species Name:</label>
        <input
          type="text"
          placeholder="e.g., Atlantic Cod"
          value={speciesName}
          onChange={(e) => setSpeciesName(e.target.value)}
        />

        <label>Years to Predict: {years}</label>
        <input
          type="range"
          min="1"
          max="50"
          value={years}
          onChange={(e) => setYears(Number(e.target.value))}
        />

        <label>Model Confidence Weight: {confidence}%</label>
        <input
          type="range"
          min="0"
          max="100"
          value={confidence}
          onChange={(e) => setConfidence(Number(e.target.value))}
        />

        {error && <p className="error-text">{error}</p>}

        <div className="button-row">
          <button className="btn-primary" onClick={handlePredict} disabled={loading}>
            {loading ? 'Predicting...' : '🔮 Predict Population'}
          </button>
          <button className="btn-secondary" onClick={handleRandomSpecies}>
            🎲 Random Species
          </button>
          <button className="btn-secondary" onClick={handleClear}>
            🧹 Clear
          </button>
        </div>
      </div>

      {result && (
        <div className="result-card">
          <h3>Prediction Result for {result.speciesName}</h3>
          <p>Predicted Population (in {result.yearsToPredict} years): <strong>{result.predictedPopulation}</strong></p>
          <p>
            Extinction Risk:{' '}
            <span style={{ color: getRiskColor(result.extinctionRisk), fontWeight: 'bold' }}>
              {result.extinctionRisk}
            </span>
          </p>
        </div>
      )}

      <div className="history-section">
        <h3>Recent Predictions</h3>
        {recentPredictions.length === 0 ? (
          <p>No predictions yet. Start by selecting a species.</p>
        ) : (
          <div className="history-grid">
            {recentPredictions.map((p) => (
              <div className="history-card" key={p.id}>
                <p><strong>{p.speciesName}</strong></p>
                <p>{p.yearsToPredict} years → {p.predictedPopulation}</p>
                <span style={{ color: getRiskColor(p.extinctionRisk) }}>{p.extinctionRisk}</span>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

export default FishDetect;