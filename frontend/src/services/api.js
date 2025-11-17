import axios from 'axios';

const API_BASE_URL = process.env.REACT_APP_API_URL || '/api';

export const searchFormations = async (keyword) => {
  const response = await axios.get(`${API_BASE_URL}/formations`, {
    params: { keyword }
  });
  return response.data;
};

export const findNearbyFormations = async (latitude, longitude, keyword, radius = 50) => {
  const response = await axios.get(`${API_BASE_URL}/formations/proches`, {
    params: { latitude, longitude, keyword, radius }
  });
  return response.data;
};

export const getAlternatives = async (formationId, latitude = null, longitude = null) => {
  const params = { formationId };
  if (latitude && longitude) {
    params.latitude = latitude;
    params.longitude = longitude;
  }
  const response = await axios.get(`${API_BASE_URL}/alternatives`, { params });
  return response.data;
};

