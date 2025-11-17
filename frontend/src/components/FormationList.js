import React from 'react';
import './FormationList.css';

function FormationList({ formations, onSelectFormation, selectedId }) {
  const formatDistance = (distance) => {
    if (!distance) return 'N/A';
    return distance < 1 
      ? `${Math.round(distance * 1000)}m` 
      : `${distance.toFixed(1)}km`;
  };

  const formatTime = (minutes) => {
    if (!minutes) return 'N/A';
    if (minutes < 60) return `${minutes}min`;
    const hours = Math.floor(minutes / 60);
    const mins = minutes % 60;
    return mins > 0 ? `${hours}h${mins}` : `${hours}h`;
  };

  return (
    <div className="FormationList">
      {formations.map((formation) => (
        <div
          key={formation.id}
          className={`formation-card ${selectedId === formation.id ? 'selected' : ''}`}
          onClick={() => onSelectFormation(formation)}
        >
          <h3>{formation.intitule}</h3>
          <p className="formation-info">
            <strong>{formation.centreNom}</strong> - {formation.centreVille}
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
            <span className="tag">{formation.niveau}</span>
            <span className="tag">{formation.domaine}</span>
          </div>
        </div>
      ))}
    </div>
  );
}

export default FormationList;

