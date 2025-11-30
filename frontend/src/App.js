import React, { useState, useEffect, useMemo } from 'react';
import './App.css';
import SearchForm from './components/SearchForm';
import FormationList from './components/FormationList';
import MapComponent from './components/MapComponent';
import FormationDetails from './components/FormationDetails';
import FiltersAndSort from './components/FiltersAndSort';
import FormationComparison from './components/FormationComparison';
import ActionsBar from './components/ActionsBar';
import ThemeToggle from './components/ThemeToggle';
import { findNearbyFormations, getAlternatives, checkApiHealth } from './services/api';
import { parseURLParams } from './utils/share';
import { trackSearch, trackFormationSelect, trackFormationCompare } from './utils/analytics';

function App() {
  const [formations, setFormations] = useState([]);
  const [selectedFormation, setSelectedFormation] = useState(null);
  const [alternatives, setAlternatives] = useState([]);
  const [userLocation, setUserLocation] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [apiStatus, setApiStatus] = useState('checking');
  const [searchParams, setSearchParams] = useState(null);
  const [filters, setFilters] = useState({});
  const [sortBy, setSortBy] = useState('distance');
  const [comparisonMode, setComparisonMode] = useState(false);
  const [comparedFormations, setComparedFormations] = useState([]);

  // Vérifier la santé de l'API au chargement
  useEffect(() => {
    const checkApi = async () => {
      const isHealthy = await checkApiHealth();
      setApiStatus(isHealthy ? 'online' : 'offline');
    };
    checkApi();
  }, []);

  // Restaurer la recherche depuis l'URL au chargement
  useEffect(() => {
    const urlParams = parseURLParams();
    if (urlParams.keyword && urlParams.location) {
      setSearchParams({
        keyword: urlParams.keyword,
        location: urlParams.location
      });
      setFilters(urlParams.filters || {});
      setSortBy(urlParams.sortBy || 'distance');
      // Déclencher la recherche automatiquement
      handleSearch(urlParams.location, urlParams.keyword);
    }
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  const handleSearch = async (location, keyword) => {
    setLoading(true);
    setError(null);
    setSelectedFormation(null);
    setAlternatives([]);
    setSearchParams({ location, keyword });

    try {
      let results = [];
      
      if (location && location.lat && location.lng) {
        setUserLocation(location);
        results = await findNearbyFormations(
          location.lat,
          location.lng,
          keyword,
          50 // rayon de 50km
        );
      } else {
        throw new Error('Localisation requise pour la recherche');
      }
      
      if (results.length === 0) {
        setError(`Aucune formation trouvée pour "${keyword}" dans votre région. Essayez d'élargir votre recherche.`);
      }
      
      setFormations(results);
      trackSearch(keyword, results.length);
    } catch (err) {
      const errorMessage = err.message || 'Erreur lors de la recherche';
      setError(errorMessage);
      console.error('Erreur de recherche:', err);
      setFormations([]);
    } finally {
      setLoading(false);
    }
  };

  const handleSelectFormation = async (formation) => {
    setSelectedFormation(formation);
    trackFormationSelect(formation.id, formation.intitule);
    
    // Scroll vers les détails sur mobile
    if (window.innerWidth < 1024) {
      setTimeout(() => {
        document.querySelector('.formation-main')?.scrollIntoView({ 
          behavior: 'smooth',
          block: 'start'
        });
      }, 100);
    }
    
    // Charger les alternatives
    try {
      const altResults = await getAlternatives(
        formation.id,
        userLocation?.lat,
        userLocation?.lng
      );
      setAlternatives(altResults || []);
    } catch (err) {
      console.error('Erreur lors du chargement des alternatives:', err);
      setAlternatives([]);
    }
  };

  const handleToggleComparison = (formation) => {
    const isInComparison = comparedFormations.some(f => f.id === formation.id);
    
    if (isInComparison) {
      setComparedFormations(comparedFormations.filter(f => f.id !== formation.id));
    } else {
      if (comparedFormations.length >= 5) {
        alert('Vous ne pouvez comparer que 5 formations maximum');
        return;
      }
      setComparedFormations([...comparedFormations, formation]);
      trackFormationCompare(formation.id);
    }
  };

  const handleClearComparison = () => {
    setComparedFormations([]);
  };

  const handleRemoveFromComparison = (formationId) => {
    setComparedFormations(comparedFormations.filter(f => f.id !== formationId));
  };

  const handleResetSearch = () => {
    setFormations([]);
    setSelectedFormation(null);
    setAlternatives([]);
    setError(null);
    setSearchParams(null);
    setFilters({});
    setSortBy('distance');
  };

  // Filtrer et trier les formations
  const filteredAndSortedFormations = useMemo(() => {
    let result = [...formations];

    // Appliquer les filtres
    if (filters.maxDistance) {
      result = result.filter(f => (f.distance || 0) <= filters.maxDistance);
    }
    if (filters.modalite) {
      result = result.filter(f => f.modalite === filters.modalite);
    }
    if (filters.niveau) {
      result = result.filter(f => f.niveau === filters.niveau);
    }
    if (filters.domaine) {
      result = result.filter(f => f.domaine === filters.domaine);
    }
    if (filters.distancielOnly) {
      result = result.filter(f => (f.pourcentageDistanciel || 0) > 0);
    }

    // Appliquer le tri
    result.sort((a, b) => {
      switch (sortBy) {
        case 'distance':
          return (a.distance || 0) - (b.distance || 0);
        case 'distance-desc':
          return (b.distance || 0) - (a.distance || 0);
        case 'temps':
          return (a.tempsTrajetVoiture || 0) - (b.tempsTrajetVoiture || 0);
        case 'temps-desc':
          return (b.tempsTrajetVoiture || 0) - (a.tempsTrajetVoiture || 0);
        case 'distanciel':
          return (b.pourcentageDistanciel || 0) - (a.pourcentageDistanciel || 0);
        case 'distanciel-desc':
          return (a.pourcentageDistanciel || 0) - (b.pourcentageDistanciel || 0);
        default:
          return 0;
      }
    });

    return result;
  }, [formations, filters, sortBy]);

  return (
    <div className="App">
      <header className="App-header">
        <div className="header-content">
          <ThemeToggle />
        </div>
      </header>

      <main className="App-main">
        <div className="results-content">
          <div className="results-left">
            <div className="search-section">
              <SearchForm 
                onSearch={handleSearch} 
                loading={loading}
                initialKeyword={searchParams?.keyword}
              />
              
              {error && (
                <div className="error-message">
                  <span className="error-icon">⚠️</span>
                  <div className="error-content">
                    <strong>Erreur</strong>
                    <p>{error}</p>
                  </div>
                  <button 
                    className="error-close"
                    onClick={() => setError(null)}
                    aria-label="Fermer le message d'erreur"
                  >
                    ×
                  </button>
                </div>
              )}

              {loading && (
                <div className="loading-container">
                  <div className="spinner"></div>
                  <p>Recherche des formations en cours...</p>
                </div>
              )}

              {!loading && formations.length === 0 && !error && (
                <div className="empty-state">
                  <div className="empty-icon">🔍</div>
                  <h3>Trouvez votre formation idéale</h3>
                  <p>Recherchez une formation ou un métier pour commencer</p>
                  <div className="hints">
                    <p className="hint-title">Exemples de recherches :</p>
                    <div className="hint-tags">
                      <span className="hint-tag">CAP Cuisine</span>
                      <span className="hint-tag">Mécanique</span>
                      <span className="hint-tag">Boulangerie</span>
                      <span className="hint-tag">Électricien</span>
                      <span className="hint-tag">Coiffure</span>
                    </div>
                  </div>
                </div>
              )}
            </div>

            {formations.length > 0 && !loading && (
              <div className="results-grid">
                {/* Colonne gauche : Filtres */}
                <div className="filters-column">
                  <div className="results-header">
                    <h2>
                      <span className="results-count">{filteredAndSortedFormations.length}</span>
                      {filteredAndSortedFormations.length !== formations.length && (
                        <span className="filtered-count"> (sur {formations.length})</span>
                      )}
                    </h2>
                  </div>

                  <FiltersAndSort
                    formations={formations}
                    filters={filters}
                    onFilterChange={setFilters}
                    sortBy={sortBy}
                    onSortChange={setSortBy}
                  />
                </div>

                {/* Colonne droite : Liste des formations */}
                <div className="results-column">
                  <ActionsBar
                    formations={filteredAndSortedFormations}
                    comparisonMode={comparisonMode}
                    setComparisonMode={setComparisonMode}
                  />
                  <FormationList
                    formations={filteredAndSortedFormations}
                    onSelectFormation={handleSelectFormation}
                    selectedId={selectedFormation?.id}
                    comparisonMode={comparisonMode}
                    comparedFormations={comparedFormations}
                    onToggleComparison={handleToggleComparison}
                  />
                </div>
              </div>
            )}
          </div>

          <div className="results-right">
            {formations.length > 0 && (
              <MapComponent
                formations={filteredAndSortedFormations}
                userLocation={userLocation}
                selectedFormation={selectedFormation}
                onSelectFormation={handleSelectFormation}
              />
            )}

            <FormationDetails
              formation={selectedFormation}
              alternatives={alternatives}
            />
            
            {comparedFormations.length > 0 && (
              <FormationComparison
                formations={comparedFormations}
                onRemove={handleRemoveFromComparison}
                onClear={handleClearComparison}
              />
            )}
          </div>
        </div>
      </main>

    </div>
  );
}

export default App;