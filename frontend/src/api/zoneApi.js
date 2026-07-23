import axios from 'axios';

const BASE_URL = 'http://localhost:8080/api';

export const getAllZones = async () => {
  const response = await axios.get(`${BASE_URL}/zones`);
  return response.data;
};

export const getZonesByType = async (zoneType) => {
  const response = await axios.get(`${BASE_URL}/zones/type/${zoneType}`);
  return response.data;
};

export const searchZones = async (keyword) => {
  const response = await axios.get(`${BASE_URL}/zones/search`, {
    params: { keyword }
  });
  return response.data;
};