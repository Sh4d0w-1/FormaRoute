/**
 * Service de géocodage utilisant Nominatim (OpenStreetMap)
 */

const NOMINATIM_BASE_URL = 'https://nominatim.openstreetmap.org';

/**
 * Recherche d'adresses avec autocomplétion
 * @param {string} query - Texte de recherche
 * @returns {Promise<Array>} Liste de suggestions d'adresses
 */
export const searchAddresses = async (query) => {
  if (!query || query.trim().length < 3) {
    return [];
  }

  try {
    const url = `${NOMINATIM_BASE_URL}/search?` +
      `q=${encodeURIComponent(query)}` +
      `&format=json` +
      `&addressdetails=1` +
      `&limit=5` +
      `&countrycodes=fr` +
      `&accept-language=fr`;

    const response = await fetch(url, {
      headers: {
        'User-Agent': 'FormaRoute/1.0'
      }
    });

    if (!response.ok) {
      throw new Error('Erreur lors de la recherche d\'adresses');
    }

    const data = await response.json();
    
    return data.map(item => ({
      displayName: item.display_name,
      lat: parseFloat(item.lat),
      lng: parseFloat(item.lon),
      address: {
        city: item.address?.city || item.address?.town || item.address?.village || '',
        postcode: item.address?.postcode || '',
        street: item.address?.road || '',
        houseNumber: item.address?.house_number || ''
      }
    }));
  } catch (error) {
    console.error('Erreur de géocodage:', error);
    return [];
  }
};

/**
 * Géocode une adresse en coordonnées GPS
 * @param {string} address - Adresse à géocoder
 * @returns {Promise<{lat: number, lng: number} | null>} Coordonnées GPS
 */
export const geocodeAddress = async (address) => {
  if (!address || address.trim().length < 3) {
    return null;
  }

  try {
    const results = await searchAddresses(address);
    if (results.length > 0) {
      return {
        lat: results[0].lat,
        lng: results[0].lng
      };
    }
    return null;
  } catch (error) {
    console.error('Erreur de géocodage:', error);
    return null;
  }
};

