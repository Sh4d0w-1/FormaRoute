import React, { useState } from 'react';
import './SearchForm.css';

function SearchForm({ onSearch, loading }) {
  const [keyword, setKeyword] = useState('');
  const [address, setAddress] = useState('');
  const [location, setLocation] = useState(null);

  const handleGeolocation = () => {
    if (!navigator.geolocation) {
      alert('La géolocalisation n\'est pas supportée par votre navigateur');
      return;
    }

    navigator.geolocation.getCurrentPosition(
      (position) => {
        const loc = {
          lat: position.coords.latitude,
          lng: position.coords.longitude
        };
        setLocation(loc);
        setAddress('Localisation actuelle');
      },
      (error) => {
        alert('Erreur de géolocalisation : ' + error.message);
      }
    );
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    
    if (!keyword.trim()) {
      alert('Veuillez saisir une formation ou un métier');
      return;
    }

    if (!location && !address.trim()) {
      alert('Veuillez saisir votre localisation ou utiliser la géolocalisation');
      return;
    }

    // TODO: Géocoder l'adresse si fournie (pour MVP, on demande la géolocalisation)
    if (!location) {
      alert('Pour le MVP, veuillez utiliser la géolocalisation ou entrez manuellement lat/lng');
      return;
    }

    onSearch(location, keyword);
  };

  return (
    <form className="SearchForm" onSubmit={handleSubmit}>
      <div className="form-group">
        <label htmlFor="location">Où habites-tu ?</label>
        <div className="location-input">
          <input
            type="text"
            id="location"
            placeholder="Adresse, ville ou cliquez sur géolocalisation"
            value={address}
            onChange={(e) => setAddress(e.target.value)}
          />
          <button
            type="button"
            onClick={handleGeolocation}
            className="geo-button"
            title="Utiliser ma position actuelle"
          >
            📍
          </button>
        </div>
        {location && (
          <div className="location-info">
            Position: {location.lat.toFixed(4)}, {location.lng.toFixed(4)}
          </div>
        )}
      </div>

      <div className="form-group">
        <label htmlFor="keyword">Que veux-tu faire ?</label>
        <input
          type="text"
          id="keyword"
          placeholder="Ex: CAP Cuisine, Mécanique, Boulangerie..."
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
          required
        />
      </div>

      <button type="submit" className="search-button" disabled={loading}>
        {loading ? 'Recherche...' : 'Rechercher'}
      </button>
    </form>
  );
}

export default SearchForm;

