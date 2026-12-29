import { api as axios } from './client';

const BASE_URL = '/api';

export const startDistressProtocol = async (data, key) => {
  const response = await axios.post(`${BASE_URL}/sos/start`, data, { headers: { 'Idempotency-Key': key } });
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
