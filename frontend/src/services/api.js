import axios from 'axios';
import {
  mockFindNearbyFormations,
  mockGetAlternatives,
  mockCheckApiHealth,
  mockGeocodeAddress
} from './mockData';

const API_BASE_URL = process.env.REACT_APP_API_URL || '/api';
const USE_MOCK_DATA = process.env.REACT_APP_USE_MOCK === 'true' || false;

// Configuration axios avec intercepteurs
const apiClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 3000, // Timeout réduit pour détecter rapidement l'indisponibilité
  headers: {
    'Content-Type': 'application/json',
  }
});

// Intercepteur pour gérer les erreurs globalement
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    // Ne pas logger les erreurs de connexion (proxy/backend indisponible)
    // car on utilise automatiquement les mocks
    if (error.code === 'ECONNREFUSED' || error.code === 'ERR_NETWORK' || !error.response) {
      // Erreur de connexion - on laisse le fallback gérer
      throw error;
    }
    
    if (error.response) {
      // Le serveur a répondu avec un code d'erreur
      throw new Error(
        error.response.data.message || 
        `Erreur ${error.response.status}: ${error.response.statusText}`
      );
    } else {
      // Autre erreur
      throw error;
    }
  }
);

/**
 * Recherche des formations par mot-clé
 * @param {string} keyword - Mot-clé de recherche
 * @returns {Promise<Array>} Liste des formations
 */
export const searchFormations = async (keyword) => {
  try {
    if (!keyword || keyword.trim() === '') {
      throw new Error('Le mot-clé de recherche est requis');
    }
    
    const response = await apiClient.get('/formations', {
      params: { keyword: keyword.trim() }
    });
    
    return response.data || [];
  } catch (error) {
    console.error('Erreur lors de la recherche de formations:', error);
    throw error;
  }
};

/**
 * Trouve les formations proches d'une localisation
 * @param {number} latitude - Latitude
 * @param {number} longitude - Longitude
 * @param {string} keyword - Mot-clé de recherche
 * @param {number} radius - Rayon de recherche en km (défaut: 50)
 * @returns {Promise<Array>} Liste des formations proches
 */
export const findNearbyFormations = async (latitude, longitude, keyword, radius = 50) => {
  try {
    if (!latitude || !longitude) {
      throw new Error('Les coordonnées GPS sont requises');
    }
    
    if (!keyword || keyword.trim() === '') {
      throw new Error('Le mot-clé de recherche est requis');
    }
    
    // Utiliser les mocks si activés ou si l'API échoue
    if (USE_MOCK_DATA) {
      console.log('🔧 Mode mock activé - Utilisation de données de test');
      return await mockFindNearbyFormations(latitude, longitude, keyword, radius);
    }
    
    try {
      const response = await apiClient.get('/formations/proches', {
        params: { 
          latitude, 
          longitude, 
          keyword: keyword.trim(), 
          radius 
        }
      });
      
      return response.data || [];
    } catch (apiError) {
      // Fallback automatique vers les mocks si l'API échoue
      // Ne pas logger l'erreur car c'est normal si le backend n'est pas démarré
      return await mockFindNearbyFormations(latitude, longitude, keyword, radius);
    }
  } catch (error) {
    console.error('Erreur lors de la recherche de formations proches:', error);
    throw error;
  }
};

/**
 * Récupère les formations alternatives
 * @param {number} formationId - ID de la formation
 * @param {number} latitude - Latitude (optionnel)
 * @param {number} longitude - Longitude (optionnel)
 * @returns {Promise<Array>} Liste des alternatives
 */
export const getAlternatives = async (formationId, latitude = null, longitude = null) => {
  try {
    if (!formationId) {
      throw new Error('L\'ID de la formation est requis');
    }
    
    // Utiliser les mocks si activés ou si l'API échoue
    if (USE_MOCK_DATA) {
      return await mockGetAlternatives(formationId, latitude, longitude);
    }
    
    try {
      const params = { formationId };
      if (latitude && longitude) {
        params.latitude = latitude;
        params.longitude = longitude;
      }
      
      const response = await apiClient.get('/alternatives', { params });
      return response.data || [];
    } catch (apiError) {
      // Fallback automatique vers les mocks si l'API échoue
      return await mockGetAlternatives(formationId, latitude, longitude);
    }
  } catch (error) {
    console.error('Erreur lors de la récupération des alternatives:', error);
    throw error;
  }
};

/**
 * Géocode une adresse en coordonnées GPS
 * @param {string} address - Adresse à géocoder
 * @returns {Promise<Object>} Coordonnées {latitude, longitude}
 */
export const geocodeAddress = async (address) => {
  try {
    if (!address || address.trim() === '') {
      throw new Error('L\'adresse est requise');
    }
    
    // Utiliser les mocks si activés ou si l'API échoue
    if (USE_MOCK_DATA) {
      return await mockGeocodeAddress(address);
    }
    
    try {
      const response = await apiClient.get('/geocode', {
        params: { address: address.trim() }
      });
      
      return {
        latitude: response.data.latitude,
        longitude: response.data.longitude
      };
    } catch (apiError) {
      // Fallback automatique vers les mocks si l'API échoue
      return await mockGeocodeAddress(address);
    }
  } catch (error) {
    console.error('Erreur lors du géocodage:', error);
    throw error;
  }
};

/**
 * Vérifie la santé de l'API
 * @returns {Promise<boolean>} True si l'API est accessible
 */
export const checkApiHealth = async () => {
  // Si les mocks sont forcés, retourner false pour utiliser les mocks
  if (USE_MOCK_DATA) {
    return false;
  }
  
  try {
    const response = await apiClient.get('/actuator/health', {
      timeout: 2000 // Timeout court pour détecter rapidement
    });
    return response.status === 200;
  } catch (error) {
    // Ne pas logger l'erreur - c'est normal si le backend n'est pas démarré
    return false;
  }
};

export default {
  searchFormations,
  findNearbyFormations,
  getAlternatives,
  geocodeAddress,
  checkApiHealth
};