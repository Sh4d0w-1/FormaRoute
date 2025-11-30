/**
 * Utilitaires pour le partage de recherche
 */

/**
 * Génère une URL partageable avec les paramètres de recherche
 * @param {Object} params - Paramètres de recherche
 * @param {string} params.keyword - Mot-clé de recherche
 * @param {Object} params.location - Localisation {lat, lng}
 * @param {Object} params.filters - Filtres appliqués
 * @param {string} params.sortBy - Critère de tri
 * @returns {string} URL partageable
 */
export const generateShareableURL = (params) => {
  const baseURL = window.location.origin + window.location.pathname;
  const urlParams = new URLSearchParams();
  
  if (params.keyword) {
    urlParams.set('q', params.keyword);
  }
  
  if (params.location && params.location.lat && params.location.lng) {
    urlParams.set('lat', params.location.lat.toString());
    urlParams.set('lng', params.location.lng.toString());
  }
  
  if (params.filters) {
    if (params.filters.maxDistance) {
      urlParams.set('distance', params.filters.maxDistance.toString());
    }
    if (params.filters.modalite) {
      urlParams.set('modalite', params.filters.modalite);
    }
    if (params.filters.niveau) {
      urlParams.set('niveau', params.filters.niveau);
    }
    if (params.filters.domaine) {
      urlParams.set('domaine', params.filters.domaine);
    }
    if (params.filters.distancielOnly) {
      urlParams.set('distanciel', 'true');
    }
  }
  
  if (params.sortBy) {
    urlParams.set('sort', params.sortBy);
  }
  
  const queryString = urlParams.toString();
  return queryString ? `${baseURL}?${queryString}` : baseURL;
};

/**
 * Parse les paramètres de l'URL pour restaurer une recherche
 * @returns {Object} Paramètres de recherche
 */
export const parseURLParams = () => {
  const urlParams = new URLSearchParams(window.location.search);
  
  const params = {
    keyword: urlParams.get('q') || null,
    location: null,
    filters: {},
    sortBy: urlParams.get('sort') || 'distance'
  };
  
  const lat = urlParams.get('lat');
  const lng = urlParams.get('lng');
  if (lat && lng) {
    params.location = {
      lat: parseFloat(lat),
      lng: parseFloat(lng)
    };
  }
  
  const distance = urlParams.get('distance');
  if (distance) {
    params.filters.maxDistance = parseInt(distance);
  }
  
  const modalite = urlParams.get('modalite');
  if (modalite) {
    params.filters.modalite = modalite;
  }
  
  const niveau = urlParams.get('niveau');
  if (niveau) {
    params.filters.niveau = niveau;
  }
  
  const domaine = urlParams.get('domaine');
  if (domaine) {
    params.filters.domaine = domaine;
  }
  
  if (urlParams.get('distanciel') === 'true') {
    params.filters.distancielOnly = true;
  }
  
  return params;
};

/**
 * Partage l'URL via l'API Web Share (mobile) ou copie dans le presse-papier
 * @param {string} url - URL à partager
 * @param {string} title - Titre du partage
 */
export const shareURL = async (url, title = 'FormaRoute - Recherche de formations') => {
  // Vérifier si l'API Web Share est disponible (mobile)
  if (navigator.share) {
    try {
      await navigator.share({
        title: title,
        text: 'Découvrez cette recherche de formations sur FormaRoute',
        url: url
      });
      return true;
    } catch (error) {
      // L'utilisateur a annulé le partage
      if (error.name !== 'AbortError') {
        console.error('Erreur lors du partage:', error);
      }
      return false;
    }
  } else {
    // Fallback: copier dans le presse-papier
    try {
      await navigator.clipboard.writeText(url);
      return true;
    } catch (error) {
      console.error('Erreur lors de la copie:', error);
      // Fallback manuel
      const textArea = document.createElement('textarea');
      textArea.value = url;
      textArea.style.position = 'fixed';
      textArea.style.opacity = '0';
      document.body.appendChild(textArea);
      textArea.select();
      try {
        document.execCommand('copy');
        return true;
      } catch (err) {
        console.error('Erreur lors de la copie manuelle:', err);
        return false;
      } finally {
        document.body.removeChild(textArea);
      }
    }
  }
};

