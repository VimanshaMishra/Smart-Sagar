import { api as axios } from './client';

const BASE_URL = '/api';

export const getSpecies = async (page = 0, size = 5, type = null) => {
  const params = { page, size };
  if (type) params.type = type;

  const response = await axios.get(`${BASE_URL}/species`, { params });
  return response.data;
};
