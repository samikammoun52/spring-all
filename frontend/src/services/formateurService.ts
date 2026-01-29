import api from './api.ts';

export const getFormateurs = async () => {
  return api.get('/api/formateurs');
};

export const getFormateurById = async (id: number) => {
  return api.get(`/api/formateurs/${id}`);
};

export const createFormateur = async (data: any) => {
  return api.post('/api/formateurs', data);
};

export const updateFormateur = async (id: number, data: any) => {
  return api.put(`/api/formateurs/${id}`, data);
};

export const deleteFormateur = async (id: number) => {
  return api.delete(`/api/formateurs/${id}`);
};

export const getCurrentFormateur = async () => {
  return api.get('/api/formateurs/me');
};

export const updateCurrentFormateur = async (data: any) => {
  return api.put('/api/formateurs/me', data);
};
