/**
 * Utilitaires pour l'export de données (PDF, CSV)
 */

/**
 * Exporte les formations en CSV
 * @param {Array} formations - Liste des formations à exporter
 * @param {string} filename - Nom du fichier (sans extension)
 */
export const exportToCSV = (formations, filename = 'formations') => {
  if (!formations || formations.length === 0) {
    alert('Aucune formation à exporter');
    return;
  }

  // Définir les colonnes
  const headers = [
    'Intitulé',
    'Centre',
    'Ville',
    'Distance (km)',
    'Temps trajet (min)',
    'Transport public',
    'Modalité',
    '% Distanciel',
    'Niveau',
    'Domaine',
    'URL Centre'
  ];

  // Créer les lignes de données
  const rows = formations.map(formation => [
    `"${(formation.intitule || '').replace(/"/g, '""')}"`,
    `"${(formation.centreNom || '').replace(/"/g, '""')}"`,
    `"${(formation.centreVille || '').replace(/"/g, '""')}"`,
    formation.distance ? formation.distance.toFixed(2) : '',
    formation.tempsTrajetVoiture || '',
    formation.transportPublic ? 'Oui' : 'Non',
    formation.modalite || '',
    formation.pourcentageDistanciel || '',
    formation.niveau || '',
    formation.domaine || '',
    formation.centreUrl || ''
  ]);

  // Créer le contenu CSV
  const csvContent = [
    headers.join(','),
    ...rows.map(row => row.join(','))
  ].join('\n');

  // Créer le blob et télécharger
  const blob = new Blob(['\ufeff' + csvContent], { type: 'text/csv;charset=utf-8;' });
  const link = document.createElement('a');
  const url = URL.createObjectURL(blob);
  
  link.setAttribute('href', url);
  link.setAttribute('download', `${filename}_${new Date().toISOString().split('T')[0]}.csv`);
  link.style.visibility = 'hidden';
  
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  
  URL.revokeObjectURL(url);
};

/**
 * Exporte les formations en PDF (utilise jsPDF)
 * @param {Array} formations - Liste des formations à exporter
 * @param {string} filename - Nom du fichier (sans extension)
 */
export const exportToPDF = async (formations, filename = 'formations') => {
  if (!formations || formations.length === 0) {
    alert('Aucune formation à exporter');
    return;
  }

  try {
    // Import dynamique de jsPDF pour réduire le bundle initial
    const { default: jsPDF } = await import('jspdf');
    const doc = new jsPDF();
    
    const pageWidth = doc.internal.pageSize.getWidth();
    const pageHeight = doc.internal.pageSize.getHeight();
    const margin = 15;
    const lineHeight = 7;
    let y = margin;
    
    // Titre
    doc.setFontSize(18);
    doc.text('Liste des Formations', margin, y);
    y += lineHeight * 2;
    
    // Informations de l'export
    doc.setFontSize(10);
    doc.setTextColor(100, 100, 100);
    doc.text(`Exporté le ${new Date().toLocaleDateString('fr-FR')}`, margin, y);
    doc.text(`Nombre de formations: ${formations.length}`, margin, y + lineHeight);
    y += lineHeight * 3;
    
    // Tableau des formations
    doc.setFontSize(12);
    doc.setTextColor(0, 0, 0);
    
    formations.forEach((formation, index) => {
      // Vérifier si on doit créer une nouvelle page
      if (y > pageHeight - margin - 30) {
        doc.addPage();
        y = margin;
      }
      
      // Intitulé
      doc.setFontSize(12);
      doc.setFont(undefined, 'bold');
      doc.text(`${index + 1}. ${formation.intitule || 'Sans titre'}`, margin, y);
      y += lineHeight;
      
      // Détails
      doc.setFont(undefined, 'normal');
      doc.setFontSize(10);
      
      const details = [
        `Centre: ${formation.centreNom || 'N/A'}`,
        `Ville: ${formation.centreVille || 'N/A'}`,
        `Distance: ${formation.distance ? formation.distance.toFixed(1) + ' km' : 'N/A'}`,
        formation.tempsTrajetVoiture ? `Temps: ${Math.floor(formation.tempsTrajetVoiture / 60)}h${formation.tempsTrajetVoiture % 60}` : '',
        `Transport: ${formation.transportPublic ? 'Oui' : 'Non'}`,
        formation.modalite ? `Modalité: ${formation.modalite}` : '',
        formation.pourcentageDistanciel ? `Distanciel: ${formation.pourcentageDistanciel}%` : ''
      ].filter(Boolean);
      
      details.forEach(detail => {
        if (y > pageHeight - margin - 10) {
          doc.addPage();
          y = margin;
        }
        doc.text(detail, margin + 5, y);
        y += lineHeight;
      });
      
      y += lineHeight; // Espace entre les formations
    });
    
    // Télécharger le PDF
    doc.save(`${filename}_${new Date().toISOString().split('T')[0]}.pdf`);
  } catch (error) {
    console.error('Erreur lors de l\'export PDF:', error);
    alert('Erreur lors de l\'export PDF. Assurez-vous que jsPDF est installé.');
  }
};

