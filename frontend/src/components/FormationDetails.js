import React from 'react';
import './FormationDetails.css';
import { formatDistance, formatTime } from '../utils/formatters';

function FormationDetails({ formation, alternatives = [] }) {
  if (!formation) {
    return (
      <div className="FormationDetails">
        <p className="no-formation">Aucune formation sélectionnée</p>
      </div>
    );
  }

  return (
    <div className="FormationDetails">
      <div className="formation-main">
        <h2>{formation.intitule || 'Formation sans titre'}</h2>
        <div className="formation-header">
          <div>
            <h3>{formation.centreNom}</h3>
            <p>{formation.centreAdresse || formation.centreVille}</p>
          </div>
        </div>

        <div className="formation-stats">
          <div className="stat-item">
            <span className="stat-label">Distance:</span>
            <span className="stat-value">{formatDistance(formation.distance)}</span>
          </div>
          {formation.tempsTrajetVoiture && (
            <div className="stat-item">
              <span className="stat-label">Temps (voiture):</span>
              <span className="stat-value">{formatTime(formation.tempsTrajetVoiture)}</span>
            </div>
          )}
          <div className="stat-item">
            <span className="stat-label">Transport public:</span>
            <span className="stat-value">
              {formation.transportPublic ? 'Disponible' : 'Non disponible'}
            </span>
          </div>
          <div className="stat-item">
            <span className="stat-label">Modalité:</span>
            <span className="stat-value">
              {formation.modalite}
              {formation.pourcentageDistanciel !== null && 
                formation.pourcentageDistanciel > 0 &&
                ` (${formation.pourcentageDistanciel}% distanciel)`
              }
            </span>
          </div>
          {formation.duree && (
            <div className="stat-item">
              <span className="stat-label">Durée:</span>
              <span className="stat-value">{formation.duree}</span>
            </div>
          )}
        </div>

        {formation.description && (
          <div className="formation-description">
            <h4>Description</h4>
            <p>{formation.description}</p>
          </div>
        )}
      </div>

      {alternatives.length > 0 && (
        <div className="alternatives-section">
          <h3>Alternatives</h3>
          <div className="alternatives-list">
            {alternatives.map((alt) => (
              <div key={alt.id} className="alternative-item">
                <h4>{alt.intitule}</h4>
                <p><strong>{alt.centreNom}</strong> - {alt.centreVille}</p>
                <div className="alternative-details">
                  {alt.distance && (
                    <span>📍 {formatDistance(alt.distance)}</span>
                  )}
                  {alt.tempsTrajetVoiture && (
                    <span>🚗 {formatTime(alt.tempsTrajetVoiture)}</span>
                  )}
                  {alt.pourcentageDistanciel !== null && alt.pourcentageDistanciel > 0 && (
                    <span>💻 {alt.pourcentageDistanciel}% distanciel</span>
                  )}
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      <div className="aides-section">
        <h3>Aides possibles</h3>
        <ul>
          <li>
            <a 
              href="https://www.normandie.fr/formation/pass-mobilite" 
              target="_blank" 
              rel="noopener noreferrer"
            >
              Pass Mobilité - Région Normandie
            </a>
          </li>
          <li>
            <a 
              href="https://www.service-public.fr/particuliers/vosdroits/F2423" 
              target="_blank" 
              rel="noopener noreferrer"
            >
              Aides à la mobilité pour les apprentis
            </a>
          </li>
        </ul>
      </div>
    </div>
  );
}

export default FormationDetails;

