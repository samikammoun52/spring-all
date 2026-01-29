import api from './api.ts';

export const getEtudiants = async () => {
  return api.get('/api/etudiants');
};

export const getEtudiantById = async (id: number) => {
  return api.get(`/api/etudiants/${id}`);
};

export const createEtudiant = async (data: any) => {
  return api.post('/api/etudiants', data);
};

export const updateEtudiant = async (id: number, data: any) => {
  return api.put(`/api/etudiants/${id}`, data);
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
