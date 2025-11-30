/**
 * Utilitaires de formatage pour l'affichage des données
 */

/**
 * Formate une distance en mètres ou kilomètres
 * @param {number} distance - Distance en kilomètres
 * @returns {string} Distance formatée (ex: "500m" ou "2.5km")
 */
export const formatDistance = (distance) => {
  if (distance === null || distance === undefined) return 'N/A';
  if (distance < 1) {
    return `${Math.round(distance * 1000)}m`;
  }
  return `${distance.toFixed(1)}km`;
};

/**
 * Formate un temps en minutes en format lisible
 * @param {number} minutes - Temps en minutes
 * @returns {string} Temps formaté (ex: "45min" ou "2h30")
 */
export const formatTime = (minutes) => {
  if (minutes === null || minutes === undefined) return 'N/A';
  if (minutes < 60) {
    return `${minutes}min`;
  }
  const hours = Math.floor(minutes / 60);
  const mins = minutes % 60;
  return mins > 0 ? `${hours}h${mins}` : `${hours}h`;
};

/**
 * Formate un pourcentage
 * @param {number} value - Valeur à formater
 * @param {number} decimals - Nombre de décimales (défaut: 0)
 * @returns {string} Pourcentage formaté (ex: "75%")
 */
export const formatPercentage = (value, decimals = 0) => {
  if (value === null || value === undefined) return 'N/A';
  return `${value.toFixed(decimals)}%`;
};

/**
 * Formate une date au format français
 * @param {string|Date} date - Date à formater
 * @returns {string} Date formatée (ex: "15 janvier 2024")
 */
export const formatDate = (date) => {
  if (!date) return 'N/A';
  try {
    const dateObj = typeof date === 'string' ? new Date(date) : date;
    return new Intl.DateTimeFormat('fr-FR', {
      day: 'numeric',
      month: 'long',
      year: 'numeric'
    }).format(dateObj);
  } catch (error) {
    return 'Date invalide';
  }
};

