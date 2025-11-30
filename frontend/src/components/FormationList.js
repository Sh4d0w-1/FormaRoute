import React from 'react';
import './FormationList.css';
import { formatDistance, formatTime } from '../utils/formatters';

function FormationList({ 
  formations = [], 
  onSelectFormation, 
  selectedId,
  comparisonMode = false,
  comparedFormations = [],
  onToggleComparison
}) {

  if (!formations || formations.length === 0) {
    return (
      <div className="FormationList empty">
        <p className="empty-message">Aucune formation à afficher</p>
      </div>
    );
  }

  const handleWebsiteClick = (e, url) => {
    e.stopPropagation(); // Empêcher la sélection de la formation
    if (url) {
      window.open(url, '_blank', 'noopener,noreferrer');
    }
  };

  const handleComparisonToggle = (e, formation) => {
    e.stopPropagation(); // Empêcher la sélection de la formation
    if (onToggleComparison) {
      onToggleComparison(formation);
    }
  };

  const isInComparison = (formationId) => {
    return comparedFormations.some(f => f.id === formationId);
  };

  return (
    <div className="FormationList">
      {comparisonMode && (
        <div className="comparison-mode-indicator">
          <span>✓ Mode comparaison activé - Sélectionnez jusqu'à 5 formations</span>
        </div>
      )}
      {formations.map((formation) => (
        <div
          key={formation.id}
          className={`formation-card ${selectedId === formation.id ? 'selected' : ''} ${isInComparison(formation.id) ? 'in-comparison' : ''}`}
          onClick={() => onSelectFormation(formation)}
        >
          {comparisonMode && (
            <div className="comparison-checkbox-container">
              <input
                type="checkbox"
                checked={isInComparison(formation.id)}
                onChange={(e) => handleComparisonToggle(e, formation)}
                onClick={(e) => e.stopPropagation()}
                className="comparison-checkbox"
                aria-label={`${isInComparison(formation.id) ? 'Retirer de' : 'Ajouter à'} la comparaison`}
              />
            </div>
          )}
          <div className="formation-card-content">
            <div className="formation-header-row">
              <h3>{formation.intitule || 'Formation sans titre'}</h3>
              {formation.isNew && (
                <span className="new-badge">Nouveau</span>
              )}
            </div>
            <p className="formation-info">
              <strong>{formation.centreNom || 'Centre non spécifié'}</strong>
              {formation.centreVille && ` - ${formation.centreVille}`}
            </p>
            {formation.distance && (
              <div className="formation-details">
                <span className="detail-item">
                  📍 {formatDistance(formation.distance)}
                </span>
                {formation.tempsTrajetVoiture && (
                  <span className="detail-item">
                    🚗 {formatTime(formation.tempsTrajetVoiture)}
                  </span>
                )}
                <span className="detail-item">
                  {formation.transportPublic ? '🚌 Transports' : '❌ Pas de transport direct'}
                </span>
                {formation.pourcentageDistanciel !== null && (
                  <span className="detail-item">
                    💻 {formation.pourcentageDistanciel}% distanciel
                  </span>
                )}
              </div>
            )}
            <div className="formation-tags">
              {formation.niveau && <span className="tag">{formation.niveau}</span>}
              {formation.domaine && <span className="tag">{formation.domaine}</span>}
            </div>
          </div>
          {formation.centreUrl && (
            <button
              className="formation-website-button"
              onClick={(e) => handleWebsiteClick(e, formation.centreUrl)}
              aria-label={`Visiter le site web de ${formation.centreNom}`}
              title={`Visiter le site web de ${formation.centreNom}`}
            >
              →
            </button>
          )}
        </div>
      ))}
    </div>
  );
}

export default FormationList;

