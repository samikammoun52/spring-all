import api from './api.ts';

export const getInscriptions = async () => {
  return api.get('/api/inscriptions');
};

export const getInscriptionsByCours = async (coursId: number) => {
  return api.get(`/api/inscriptions/cours/${coursId}`);
};

export const getInscriptionsByEtudiant = async (etudiantId: number) => {
  return api.get(`/api/inscriptions/etudiant/${etudiantId}`);
};

export const createInscription = async (etudiantId: number, coursId: number) => {
  return api.post('/api/inscriptions/inscrire', { etudiantId, coursId });
};

export const deleteInscription = async (id: number) => {
  return api.delete(`/api/inscriptions/${id}`);
};

export const desinscrire = async (etudiantId: number, coursId: number) => {
  return api.delete(`/api/inscriptions/desinscrire/${etudiantId}/${coursId}`);
};

export const countInscriptionsByCours = async (coursId: number) => {
  return api.get(`/api/inscriptions/count/cours/${coursId}`);
};
