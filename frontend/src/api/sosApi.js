import axios from 'axios';

const BASE_URL = 'http://localhost:8080/api';

export const startDistressProtocol = async (data) => {
  const response = await axios.post(`${BASE_URL}/sos/start`, data);
  return response.data;
};

export const getAllStations = async () => {
  const response = await axios.get(`${BASE_URL}/sos/stations`);
  return response.data;
};

export const getNearestStation = async (lat, lng) => {
  const response = await axios.get(`${BASE_URL}/sos/nearest-station`, {
    params: { lat, lng }
  });
  return response.data;
};