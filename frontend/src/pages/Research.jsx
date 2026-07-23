import { useEffect, useState } from 'react';
import { getSpecies } from '../api/speciesApi';

function Research() {
  const [data, setData] = useState(null);
  const [currentPage, setCurrentPage] = useState(0);
  const [filterType, setFilterType] = useState('');
  const [loading, setLoading] = useState(true);

  const PAGE_SIZE = 5;

  useEffect(() => {
    loadSpecies();
  }, [currentPage, filterType]);   // Jab bhi page ya filter change ho, dobara load karo

  const loadSpecies = async () => {
    setLoading(true);
    try {
      const result = await getSpecies(currentPage, PAGE_SIZE, filterType || null);
      setData(result);
    } catch (err) {
      console.error('Error loading species:', err);
    }
    setLoading(false);
  };

  const handleFilterChange = (type) => {
    setFilterType(type);
    setCurrentPage(0);   // Filter change hone par pehle page pe wapas jaao
  };

  const handleNextPage = () => {
    if (data && currentPage < data.totalPages - 1) {
      setCurrentPage(currentPage + 1);
    }
  };

  const handlePrevPage = () => {
    if (currentPage > 0) {
      setCurrentPage(currentPage - 1);
    }
  };

  return (
    <div className="research-container">
      <h1>Indian Marine & Fish Biodiversity Explorer</h1>

      {/* Summary Cards */}
      {data && (
        <div className="summary-grid">
          <div className="summary-card">
            <p className="summary-number">{data.uniqueSpeciesCount}</p>
            <p className="summary-label">Unique Species</p>
          </div>
          <div className="summary-card">
            <p className="summary-number">{data.totalRecords}</p>
            <p className="summary-label">Total Records</p>
          </div>
          <div className="summary-card">
            <p className="summary-number">{data.avgDepth}m</p>
            <p className="summary-label">Avg Depth</p>
          </div>
        </div>
      )}

      {/* Filters */}
      <div className="filter-bar">
        <button
          className={filterType === '' ? 'filter-btn active' : 'filter-btn'}
          onClick={() => handleFilterChange('')}
        >
          All Species
        </button>
        <button
          className={filterType === 'FISH' ? 'filter-btn active' : 'filter-btn'}
          onClick={() => handleFilterChange('FISH')}
        >
          Fish
        </button>
        <button
          className={filterType === 'CRUSTACEAN' ? 'filter-btn active' : 'filter-btn'}
          onClick={() => handleFilterChange('CRUSTACEAN')}
        >
          Crustacean
        </button>
        <button
          className={filterType === 'MOLLUSK' ? 'filter-btn active' : 'filter-btn'}
          onClick={() => handleFilterChange('MOLLUSK')}
        >
          Mollusk
        </button>
        <button
          className={filterType === 'MAMMAL' ? 'filter-btn active' : 'filter-btn'}
          onClick={() => handleFilterChange('MAMMAL')}
        >
          Mammal
        </button>
      </div>

      {/* Species List */}
      {loading ? (
        <p>Loading species...</p>
      ) : (
        <>
          <div className="species-grid">
            {data?.species.map((sp) => (
              <div className="species-card" key={sp.id}>
                <h4>{sp.commonName}</h4>
                <p className="scientific-name"><em>{sp.scientificName}</em></p>
                <p>Type: {sp.speciesType}</p>
                <p>Depth: {sp.depthMeters}m</p>
                <p>Region: {sp.region}</p>
              </div>
            ))}
          </div>

          {/* Pagination Controls */}
          <div className="pagination-controls">
            <button onClick={handlePrevPage} disabled={currentPage === 0}>
              ← Previous
            </button>
            <span>
              Page {currentPage + 1} of {data?.totalPages || 1}
            </span>
            <button onClick={handleNextPage} disabled={data && currentPage >= data.totalPages - 1}>
              Next →
            </button>
          </div>
        </>
      )}
    </div>
  );
}

export default Research;