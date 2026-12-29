import { api as axios } from './client';

const BASE_URL = '/api';

export const getMarketPrices = async () => {
  const response = await axios.get(`${BASE_URL}/market/prices`);
  return response.data;
};

export const getOceanIntelligence = async () => {
  const response = await axios.get(`${BASE_URL}/home/ocean-intelligence`);
  return response.data;
};
