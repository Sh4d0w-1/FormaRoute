import React, { useState, useEffect, useRef } from 'react';
import './SearchForm.css';
import { searchAddresses, geocodeAddress } from '../services/geocoding';

function SearchForm({ onSearch, loading, initialKeyword = '' }) {
  const [keyword, setKeyword] = useState(initialKeyword);
  const [address, setAddress] = useState('');
  const [location, setLocation] = useState(null);
  const [geoLoading, setGeoLoading] = useState(false);
  const [geoError, setGeoError] = useState(null);
  const [formErrors, setFormErrors] = useState({});
  const [addressSuggestions, setAddressSuggestions] = useState([]);
  const [showSuggestions, setShowSuggestions] = useState(false);
  const [isGeocoding, setIsGeocoding] = useState(false);
  const addressInputRef = useRef(null);
  const suggestionsRef = useRef(null);

  useEffect(() => {
    if (initialKeyword) {
      setKeyword(initialKeyword);
    }
  }, [initialKeyword]);

  const validateForm = () => {
    const errors = {};

    if (!keyword.trim()) {
      errors.keyword = 'Veuillez saisir une formation ou un métier';
    } else if (keyword.trim().length < 3) {
      errors.keyword = 'Le mot-clé doit contenir au moins 3 caractères';
    }

    if (!location && !address.trim()) {
      errors.location = 'Veuillez saisir votre localisation ou utiliser la géolocalisation';
    }

    setFormErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleGeolocation = () => {
    if (!navigator.geolocation) {
      setGeoError('La géolocalisation n\'est pas supportée par votre navigateur');
      return;
    }

    setGeoLoading(true);
    setGeoError(null);

    navigator.geolocation.getCurrentPosition(
      (position) => {
        const loc = {
          lat: position.coords.latitude,
          lng: position.coords.longitude
        };
        setLocation(loc);
        setAddress('📍 Position actuelle');
        setGeoLoading(false);
        setFormErrors({...formErrors, location: null});
      },
      (error) => {
        let errorMessage = 'Erreur de géolocalisation';
        
        switch(error.code) {
          case error.PERMISSION_DENIED:
            errorMessage = 'Accès à la localisation refusé. Veuillez autoriser l\'accès dans les paramètres de votre navigateur.';
            break;
          case error.POSITION_UNAVAILABLE:
            errorMessage = 'Position indisponible. Vérifiez vos paramètres GPS.';
            break;
          case error.TIMEOUT:
            errorMessage = 'Délai d\'attente dépassé. Réessayez.';
            break;
          default:
            errorMessage = error.message;
        }
        
        setGeoError(errorMessage);
        setGeoLoading(false);
      },
      {
        enableHighAccuracy: true,
        timeout: 10000,
        maximumAge: 0
      }
    );
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!validateForm()) {
      return;
    }

    if (!location) {
      // Essayer de géocoder l'adresse si elle a été saisie
      if (address.trim().length >= 3) {
        setIsGeocoding(true);
        const geocoded = await geocodeAddress(address);
        if (geocoded) {
          setLocation(geocoded);
          setIsGeocoding(false);
          // Appeler onSearch avec la localisation géocodée
          onSearch(geocoded, keyword);
        } else {
          setIsGeocoding(false);
          setFormErrors({
            ...formErrors,
            location: 'Adresse introuvable. Veuillez utiliser la géolocalisation ou sélectionner une suggestion.'
          });
        }
        return;
      } else {
        setFormErrors({
          ...formErrors,
          location: 'Veuillez saisir une adresse ou utiliser la géolocalisation'
        });
        return;
      }
    }

    onSearch(location, keyword);
  };

  const handleKeywordChange = (e) => {
    setKeyword(e.target.value);
    if (formErrors.keyword) {
      setFormErrors({...formErrors, keyword: null});
    }
  };

  // Recherche d'adresses avec debounce
  useEffect(() => {
    const timeoutId = setTimeout(async () => {
      if (address.trim().length >= 3 && !location) {
        const suggestions = await searchAddresses(address);
        setAddressSuggestions(suggestions);
        setShowSuggestions(suggestions.length > 0);
      } else {
        setAddressSuggestions([]);
        setShowSuggestions(false);
      }
    }, 300);

    return () => clearTimeout(timeoutId);
  }, [address, location]);

  // Fermer les suggestions en cliquant en dehors
  useEffect(() => {
    const handleClickOutside = (event) => {
      if (
        suggestionsRef.current &&
        !suggestionsRef.current.contains(event.target) &&
        addressInputRef.current &&
        !addressInputRef.current.contains(event.target)
      ) {
        setShowSuggestions(false);
      }
    };

    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  const handleAddressChange = async (e) => {
    const value = e.target.value;
    setAddress(value);
    setLocation(null); // Réinitialiser la localisation si l'adresse change
    if (formErrors.location) {
      setFormErrors({...formErrors, location: null});
    }
  };

  const handleSelectSuggestion = async (suggestion) => {
    setAddress(suggestion.displayName);
    setLocation({ lat: suggestion.lat, lng: suggestion.lng });
    setShowSuggestions(false);
    setAddressSuggestions([]);
    setFormErrors({...formErrors, location: null});
  };

  const handleAddressBlur = () => {
    // Si l'utilisateur a tapé une adresse mais n'a pas sélectionné de suggestion
    if (address.trim().length >= 3 && !location && !isGeocoding) {
      setIsGeocoding(true);
      geocodeAddress(address).then(geocoded => {
        if (geocoded) {
          setLocation(geocoded);
        }
        setIsGeocoding(false);
      }).catch(() => {
        setIsGeocoding(false);
      });
    }
  };

  const handleClearLocation = () => {
    setLocation(null);
    setAddress('');
    setGeoError(null);
  };

  return (
    <form className="SearchForm" onSubmit={handleSubmit}>
      <div className="form-row">
        <div className="form-group">
          <label htmlFor="location">
            <span className="label-icon">📍</span>
            Où habites-tu ?
          </label>
          <div className="location-input">
            <input
              ref={addressInputRef}
              type="text"
              id="location"
              placeholder="Tapez une adresse ou utilisez la géolocalisation →"
              value={address}
              onChange={handleAddressChange}
              onBlur={handleAddressBlur}
              onFocus={() => addressSuggestions.length > 0 && setShowSuggestions(true)}
              disabled={geoLoading || isGeocoding}
              className={formErrors.location ? 'input-error' : ''}
              aria-invalid={!!formErrors.location}
              aria-describedby={formErrors.location ? 'location-error' : undefined}
              autoComplete="off"
            />
            {showSuggestions && addressSuggestions.length > 0 && (
              <div ref={suggestionsRef} className="address-suggestions">
                {addressSuggestions.map((suggestion, index) => (
                  <button
                    key={index}
                    type="button"
                    className="suggestion-item"
                    onClick={() => handleSelectSuggestion(suggestion)}
                    onMouseDown={(e) => e.preventDefault()} // Empêcher le blur
                  >
                    <span className="suggestion-icon">📍</span>
                    <span className="suggestion-text">{suggestion.displayName}</span>
                  </button>
                ))}
              </div>
            )}
            {location ? (
              <button
                type="button"
                onClick={handleClearLocation}
                className="geo-button clear-button"
                title="Effacer la localisation"
                aria-label="Effacer la localisation"
              >
                ✕
              </button>
            ) : (
              <button
                type="button"
                onClick={handleGeolocation}
                className="geo-button"
                disabled={geoLoading}
                title="Utiliser ma position actuelle"
                aria-label="Utiliser ma position actuelle"
              >
                {geoLoading ? '⏳' : '🎯'}
              </button>
            )}
          </div>
          {location && (
            <div className="location-info success">
              ✓ Position enregistrée: {location.lat.toFixed(4)}, {location.lng.toFixed(4)}
            </div>
          )}
          {geoError && (
            <div className="location-info error">
              ⚠️ {geoError}
            </div>
          )}
          {formErrors.location && (
            <div id="location-error" className="form-error" role="alert">
              {formErrors.location}
            </div>
          )}
        </div>

        <div className="form-group">
          <label htmlFor="keyword">
            <span className="label-icon">🎓</span>
            Que veux-tu faire ?
          </label>
          <input
            type="text"
            id="keyword"
            placeholder="Ex: CAP Cuisine, Mécanique, Boulangerie..."
            value={keyword}
            onChange={handleKeywordChange}
            required
            className={formErrors.keyword ? 'input-error' : ''}
            aria-invalid={!!formErrors.keyword}
            aria-describedby={formErrors.keyword ? 'keyword-error' : undefined}
            autoComplete="off"
          />
          {formErrors.keyword && (
            <div id="keyword-error" className="form-error" role="alert">
              {formErrors.keyword}
            </div>
          )}
          <div className="suggestions">
            <span className="suggestions-label">Suggestions:</span>
            <div className="suggestions-tags">
              {['CAP Cuisine', 'Mécanique', 'Coiffure', 'Électricien'].map(suggestion => (
                <button
                  key={suggestion}
                  type="button"
                  className="suggestion-tag"
                  onClick={() => setKeyword(suggestion)}
                  disabled={loading}
                >
                  {suggestion}
                </button>
              ))}
            </div>
          </div>
        </div>
      </div>

      <button 
        type="submit" 
        className="search-button" 
        disabled={loading || geoLoading}
        aria-busy={loading}
      >
        {loading ? (
          <>
            <span className="button-spinner"></span>
            Recherche en cours...
          </>
        ) : (
          <>
            <span className="button-icon">🔍</span>
            Rechercher ma formation
          </>
        )}
      </button>
    </form>
  );
}

export default SearchForm;