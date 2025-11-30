import React from 'react';
import './FormationComparison.css';
import { formatDistance, formatTime } from '../utils/formatters';

function FormationComparison({ formations, onRemove, onClear }) {
  if (!formations || formations.length === 0) {
    return null;
  }

  const comparisonFields = [
    { key: 'intitule', label: 'Intitulé' },
    { key: 'centreNom', label: 'Centre' },
    { key: 'centreVille', label: 'Ville' },
    { key: 'distance', label: 'Distance', format: formatDistance },
    { key: 'tempsTrajetVoiture', label: 'Temps trajet', format: formatTime },
    { key: 'transportPublic', label: 'Transport public', format: (val) => val ? 'Oui' : 'Non' },
    { key: 'modalite', label: 'Modalité' },
    { key: 'pourcentageDistanciel', label: '% Distanciel', format: (val) => val ? `${val}%` : 'N/A' },
    { key: 'niveau', label: 'Niveau' },
    { key: 'domaine', label: 'Domaine' }
  ];

  return (
    <div className="FormationComparison">
      <div className="comparison-header">
        <h3>Comparaison ({formations.length} formation{formations.length > 1 ? 's' : ''})</h3>
        <button 
          className="clear-comparison-button"
          onClick={onClear}
          aria-label="Effacer la comparaison"
        >
          ✕ Effacer
        </button>
      </div>
      
      <div className="comparison-table-container">
        <table className="comparison-table">
          <thead>
            <tr>
              <th>Critère</th>
              {formations.map((formation, index) => (
                <th key={formation.id || index}>
                  <div className="formation-header-cell">
                    <span className="formation-title">{formation.intitule || 'Sans titre'}</span>
                    <button
                      className="remove-formation-button"
                      onClick={() => onRemove(formation.id)}
                      aria-label={`Retirer ${formation.intitule} de la comparaison`}
                    >
                      ✕
                    </button>
                  </div>
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {comparisonFields.map(field => (
              <tr key={field.key}>
                <td className="field-label">{field.label}</td>
                {formations.map((formation, index) => {
                  const value = formation[field.key];
                  const displayValue = field.format 
                    ? field.format(value)
                    : (value !== null && value !== undefined ? value : 'N/A');
                  
                  return (
                    <td key={formation.id || index} className="field-value">
                      {displayValue}
                    </td>
                  );
                })}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

export default FormationComparison;

