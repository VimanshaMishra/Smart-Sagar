import { api as axios } from './client';

const BASE_URL = '/api';

export const getAllZones = async () => {
  const response = await axios.get(`${BASE_URL}/zones`, { timeout: 26000 });
  return response.data;
};

export const getZonesByType = async (zoneType) => {
  const response = await axios.get(`${BASE_URL}/zones/type/${zoneType}`);
  return response.data;
};

export const searchZones = async (keyword) => {
  const response = await axios.get(`${BASE_URL}/zones/search`, {
    params: { keyword },
  });
  return response.data;
};
