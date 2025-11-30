import React, { useState } from 'react';
import './ActionsBar.css';
import { exportToPDF } from '../utils/export';
import { trackExport } from '../utils/analytics';

function ActionsBar({ formations, comparisonMode, setComparisonMode }) {
  const [exporting, setExporting] = useState(false);

  const handleExportPDF = async () => {
    setExporting(true);
    try {
      await exportToPDF(formations, 'formations_formaroute');
      trackExport('pdf', formations.length);
    } catch (error) {
      console.error('Erreur export PDF:', error);
    } finally {
      setTimeout(() => setExporting(false), 500);
    }
  };

  if (!formations || formations.length === 0) {
    return null;
  }

  return (
    <div className="ActionsBar">
      <div className="actions-group">
        <button
          className={`action-button compare-button ${comparisonMode ? 'active' : ''}`}
          onClick={() => setComparisonMode(!comparisonMode)}
          title={comparisonMode ? 'Désactiver le mode comparaison' : 'Activer le mode comparaison'}
          aria-label={comparisonMode ? 'Désactiver le mode comparaison' : 'Activer le mode comparaison'}
        >
          {comparisonMode ? '✓' : '⚖️'} Comparer
        </button>
        <button
          className="action-button export-button"
          onClick={handleExportPDF}
          disabled={exporting}
          title="Exporter en PDF"
          aria-label="Exporter les résultats en PDF"
        >
          {exporting ? '⏳' : '📄'} PDF
        </button>
      </div>
    </div>
  );
}

export default ActionsBar;

