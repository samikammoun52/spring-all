import api from './api.ts';

export const getPlannings = async () => {
  return api.get('/api/planning');
};

export const getMesSeances = async () => {
  return api.get('/api/planning/mes-seances');
};

export const getMesSeancesFormateur = async () => {
  return api.get('/api/planning/mes-seances-formateur');
};

export const getPlanningById = async (id: number) => {
  return api.get(`/api/planning/${id}`);
};

export const createPlanning = async (data: any) => {
  return api.post('/api/planning', data);
};

export const updatePlanning = async (id: number, data: any) => {
  return api.put(`/api/planning/${id}`, data);
};

export const deletePlanning = async (id: number) => {
  return api.delete(`/api/planning/${id}`);
};
