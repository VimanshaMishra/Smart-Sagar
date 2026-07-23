import axios from 'axios';

const BASE_URL = 'http://localhost:8080/api';

export const predictFishPopulation = async (data) => {
  const response = await axios.post(`${BASE_URL}/fish/predict`, data);
  return response.data;
};

export const getRecentPredictions = async () => {
  const response = await axios.get(`${BASE_URL}/fish/predictions`);
  return response.data;
};