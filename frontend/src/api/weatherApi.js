import axios from 'axios';

const BASE_URL = 'http://localhost:8080/api';

export const getWeatherByCoords = async (lat, lng) => {
  const response = await axios.get(`${BASE_URL}/weather`, {
    params: { lat, lng }
  });
  return response.data;
};
