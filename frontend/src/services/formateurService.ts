import api from './api';

// Helper pour transformer les données du formulaire vers le format backend
const transformToBackend = (data: any) => {
  const { password, ...rest } = data;
  return {
    ...rest,
    motDePasse: password || undefined
  };
};

export const getFormateurs = async () => {
  const response = await api.get('/api/formateurs');
  console.log('getFormateurs response:', response);
  return response;
};

export const getFormateurById = async (id: number) => {
  return api.get(`/api/formateurs/${id}`);
};

export const createFormateur = async (data: any) => {
  return api.post('/api/formateurs', transformToBackend(data));
};

export const updateFormateur = async (id: number, data: any) => {
  return api.put(`/api/formateurs/${id}`, transformToBackend(data));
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
