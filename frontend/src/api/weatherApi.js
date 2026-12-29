import { api as axios } from './client';

const BASE_URL = '/api';

export const getWeatherByCoords = async (lat, lng) => {
  const response = await axios.get(`${BASE_URL}/weather`, {
    params: { lat, lng }
  });
  return response.data;
};
