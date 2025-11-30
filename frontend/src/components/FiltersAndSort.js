import React, { useMemo } from 'react';
import './FiltersAndSort.css';

function FiltersAndSort({ 
  formations = [],
  filters,
  onFilterChange,
  sortBy,
  onSortChange
}) {
  // Mémoïser les valeurs uniques pour les filtres (optimisation performance)
  const domaines = useMemo(() => {
    return [...new Set(formations.map(f => f.domaine).filter(Boolean))].sort();
  }, [formations]);

  const niveaux = useMemo(() => {
    return [...new Set(formations.map(f => f.niveau).filter(Boolean))].sort();
  }, [formations]);

  const modalites = useMemo(() => {
    return [...new Set(formations.map(f => f.modalite).filter(Boolean))].sort();
  }, [formations]);

  const maxDistance = useMemo(() => {
    return Math.max(...formations.map(f => f.distance || 0), 50);
  }, [formations]);

  return (
    <div className="FiltersAndSort">
      <div className="filters-section">
        <h3 className="filters-title">🔍 Filtres</h3>
        
        {/* Filtre distance max */}
        <div className="filter-group">
          <label htmlFor="maxDistance">
            Distance max: <span className="filter-value">{filters.maxDistance || maxDistance} km</span>
          </label>
          <input
            type="range"
            id="maxDistance"
            min="5"
            max={Math.ceil(maxDistance / 10) * 10}
            step="5"
            value={filters.maxDistance || maxDistance}
            onChange={(e) => onFilterChange({ ...filters, maxDistance: parseInt(e.target.value) })}
          />
        </div>

        {/* Filtre modalité */}
        {modalites.length > 0 && (
          <div className="filter-group">
            <label htmlFor="modalite">Modalité</label>
            <select
              id="modalite"
              value={filters.modalite || ''}
              onChange={(e) => onFilterChange({ ...filters, modalite: e.target.value || null })}
            >
              <option value="">Toutes</option>
              {modalites.map(modalite => (
                <option key={modalite} value={modalite}>{modalite}</option>
              ))}
            </select>
          </div>
        )}

        {/* Filtre niveau */}
        {niveaux.length > 0 && (
          <div className="filter-group">
            <label htmlFor="niveau">Niveau</label>
            <select
              id="niveau"
              value={filters.niveau || ''}
              onChange={(e) => onFilterChange({ ...filters, niveau: e.target.value || null })}
            >
              <option value="">Tous</option>
              {niveaux.map(niveau => (
                <option key={niveau} value={niveau}>{niveau}</option>
              ))}
            </select>
          </div>
        )}

        {/* Filtre domaine */}
        {domaines.length > 0 && (
          <div className="filter-group">
            <label htmlFor="domaine">Domaine</label>
            <select
              id="domaine"
              value={filters.domaine || ''}
              onChange={(e) => onFilterChange({ ...filters, domaine: e.target.value || null })}
            >
              <option value="">Tous</option>
              {domaines.map(domaine => (
                <option key={domaine} value={domaine}>{domaine}</option>
              ))}
            </select>
          </div>
        )}

        {/* Filtre distanciel */}
        <div className="filter-group">
          <label>
            <input
              type="checkbox"
              checked={filters.distancielOnly || false}
              onChange={(e) => onFilterChange({ ...filters, distancielOnly: e.target.checked })}
            />
            Uniquement avec distanciel
          </label>
        </div>

        {/* Bouton réinitialiser */}
        {(filters.maxDistance || filters.modalite || filters.niveau || filters.domaine || filters.distancielOnly) && (
          <button
            className="reset-filters-button"
            onClick={() => onFilterChange({})}
          >
            🔄 Réinitialiser les filtres
          </button>
        )}
      </div>

      <div className="sort-section">
        <h3 className="sort-title">📊 Trier par</h3>
        <select
          className="sort-select"
          value={sortBy || 'distance'}
          onChange={(e) => onSortChange(e.target.value)}
        >
          <option value="distance">Distance (plus proche)</option>
          <option value="distance-desc">Distance (plus loin)</option>
          <option value="temps">Temps de trajet (plus court)</option>
          <option value="temps-desc">Temps de trajet (plus long)</option>
          <option value="distanciel">% Distanciel (plus élevé)</option>
          <option value="distanciel-desc">% Distanciel (plus faible)</option>
        </select>
      </div>
    </div>
  );
}

export default FiltersAndSort;

