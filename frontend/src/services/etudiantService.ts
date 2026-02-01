import api from './api';

// Helper pour transformer les données du formulaire vers le format backend
const transformToBackend = (data: any) => {
  const { password, ...rest } = data;
  return {
    ...rest,
    motDePasse: password || undefined
  };
};

export const getEtudiants = async () => {
  return api.get('/api/etudiants');
};

export const getEtudiantById = async (id: number) => {
  return api.get(`/api/etudiants/${id}`);
};

export const createEtudiant = async (data: any) => {
  return api.post('/api/etudiants', transformToBackend(data));
};

export const updateEtudiant = async (id: number, data: any) => {
  return api.put(`/api/etudiants/${id}`, transformToBackend(data));
};

export const deleteEtudiant = async (id: number) => {
  return api.delete(`/api/etudiants/${id}`);
};

export const getCurrentEtudiant = async () => {
  return api.get('/api/etudiants/me');
};

export const updateCurrentEtudiant = async (data: any) => {
  return api.put('/api/etudiants/me', data);
};
