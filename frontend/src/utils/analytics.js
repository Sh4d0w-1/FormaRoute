/**
 * Service d'analytics pour tracker les interactions utilisateur
 */

// Événements trackés
export const AnalyticsEvents = {
  SEARCH: 'search',
  FORMATION_SELECT: 'formation_select',
  FORMATION_COMPARE: 'formation_compare',
  FILTER_APPLY: 'filter_apply',
  SORT_APPLY: 'sort_apply',
  EXPORT_CSV: 'export_csv',
  EXPORT_PDF: 'export_pdf',
  SHARE: 'share',
  MAP_VIEW: 'map_view',
  FORMATION_DETAILS_VIEW: 'formation_details_view'
};

/**
 * Track un événement
 * @param {string} eventName - Nom de l'événement
 * @param {Object} properties - Propriétés de l'événement
 */
export const trackEvent = (eventName, properties = {}) => {
  // En production, vous pouvez intégrer Google Analytics, Mixpanel, etc.
  // Pour l'instant, on log dans la console et localStorage pour debug
  
  const event = {
    name: eventName,
    properties,
    timestamp: new Date().toISOString()
  };
  
  // Log en développement
  if (process.env.NODE_ENV === 'development') {
    console.log('[Analytics]', event);
  }
  
  // Stocker dans localStorage pour analyse (limité à 100 événements)
  try {
    const stored = localStorage.getItem('analytics_events');
    const events = stored ? JSON.parse(stored) : [];
    events.push(event);
    
    // Garder seulement les 100 derniers événements
    if (events.length > 100) {
      events.shift();
    }
    
    localStorage.setItem('analytics_events', JSON.stringify(events));
  } catch (error) {
    console.error('Erreur lors du stockage analytics:', error);
  }
  
  // Intégration Google Analytics (si disponible)
  if (window.gtag) {
    window.gtag('event', eventName, properties);
  }
  
  // Intégration avec d'autres services d'analytics
  // Exemple: Mixpanel, Amplitude, etc.
};

/**
 * Track une recherche
 * @param {string} keyword - Mot-clé recherché
 * @param {number} resultsCount - Nombre de résultats
 */
export const trackSearch = (keyword, resultsCount) => {
  trackEvent(AnalyticsEvents.SEARCH, {
    keyword,
    results_count: resultsCount
  });
};

/**
 * Track la sélection d'une formation
 * @param {string} formationId - ID de la formation
 * @param {string} formationTitle - Titre de la formation
 */
export const trackFormationSelect = (formationId, formationTitle) => {
  trackEvent(AnalyticsEvents.FORMATION_SELECT, {
    formation_id: formationId,
    formation_title: formationTitle
  });
};

/**
 * Track l'ajout d'une formation à la comparaison
 * @param {string} formationId - ID de la formation
 */
export const trackFormationCompare = (formationId) => {
  trackEvent(AnalyticsEvents.FORMATION_COMPARE, {
    formation_id: formationId
  });
};

/**
 * Track l'export de données
 * @param {string} format - Format d'export ('csv' ou 'pdf')
 * @param {number} count - Nombre de formations exportées
 */
export const trackExport = (format, count) => {
  trackEvent(format === 'csv' ? AnalyticsEvents.EXPORT_CSV : AnalyticsEvents.EXPORT_PDF, {
    format,
    count
  });
};

/**
 * Track le partage
 * @param {string} method - Méthode de partage ('url', 'web_share', etc.)
 */
export const trackShare = (method) => {
  trackEvent(AnalyticsEvents.SHARE, {
    method
  });
};

/**
 * Récupère les statistiques d'utilisation
 * @returns {Object} Statistiques
 */
export const getAnalyticsStats = () => {
  try {
    const stored = localStorage.getItem('analytics_events');
    const events = stored ? JSON.parse(stored) : [];
    
    const stats = {
      total_events: events.length,
      searches: events.filter(e => e.name === AnalyticsEvents.SEARCH).length,
      formations_viewed: events.filter(e => e.name === AnalyticsEvents.FORMATION_SELECT).length,
      exports: events.filter(e => e.name === AnalyticsEvents.EXPORT_CSV || e.name === AnalyticsEvents.EXPORT_PDF).length,
      shares: events.filter(e => e.name === AnalyticsEvents.SHARE).length
    };
    
    return stats;
  } catch (error) {
    console.error('Erreur lors de la récupération des stats:', error);
    return null;
  }
};

