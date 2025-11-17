import React, { useState } from 'react';
import './App.css';
import SearchForm from './components/SearchForm';
import FormationList from './components/FormationList';
import MapComponent from './components/MapComponent';
import FormationDetails from './components/FormationDetails';
import { searchFormations, findNearbyFormations } from './services/api';

function App() {
  const [formations, setFormations] = useState([]);
  const [selectedFormation, setSelectedFormation] = useState(null);
  const [alternatives, setAlternatives] = useState([]);
  const [userLocation, setUserLocation] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const handleSearch = async (location, keyword) => {
    setLoading(true);
    setError(null);
    setSelectedFormation(null);
    setAlternatives([]);

    try {
      let results = [];
      
      if (location && location.lat && location.lng) {
        setUserLocation(location);
        // Recherche avec géolocalisation
        results = await findNearbyFormations(
          location.lat,
          location.lng,
          keyword
        );
      } else {
        // Recherche simple par mot-clé
        results = await searchFormations(keyword);
      }
      
      setFormations(results);
    } catch (err) {
      setError('Erreur lors de la recherche : ' + err.message);
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleSelectFormation = async (formation) => {
    setSelectedFormation(formation);
    
    // Charger les alternatives
    try {
      const altResults = await fetch(
        `/api/alternatives?formationId=${formation.id}${userLocation ? `&latitude=${userLocation.lat}&longitude=${userLocation.lng}` : ''}`
      ).then(res => res.json());
      
      setAlternatives(altResults);
    } catch (err) {
      console.error('Erreur lors du chargement des alternatives:', err);
    }
  };

  return (
    <div className="App">
      <header className="App-header">
        <h1>FormaRoute</h1>
        <p className="subtitle">Ma formation accessible</p>
      </header>

      <main className="App-main">
        <div className="search-section">
          <SearchForm onSearch={handleSearch} loading={loading} />
          {error && <div className="error-message">{error}</div>}
        </div>

        {formations.length > 0 && (
          <div className="results-section">
            <div className="results-left">
              <h2>Formations trouvées ({formations.length})</h2>
              <FormationList
                formations={formations}
                onSelectFormation={handleSelectFormation}
                selectedId={selectedFormation?.id}
              />
            </div>

            <div className="results-right">
              <MapComponent
                formations={formations}
                userLocation={userLocation}
                selectedFormation={selectedFormation}
                onSelectFormation={handleSelectFormation}
              />

              {selectedFormation && (
                <FormationDetails
                  formation={selectedFormation}
                  alternatives={alternatives}
                />
              )}
            </div>
          </div>
        )}

        {!loading && formations.length === 0 && (
          <div className="empty-state">
            <p>Recherchez une formation ou un métier pour commencer</p>
            <p className="hint">Exemple : "CAP Cuisine", "Mécanique", "Boulangerie"</p>
          </div>
        )}
      </main>
    </div>
  );
}

export default App;

